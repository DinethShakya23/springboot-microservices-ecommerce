package com.ecommerce.orderservice.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.orderservice.client.CartServiceClient;
import com.ecommerce.orderservice.dto.CartDto;
import com.ecommerce.orderservice.dto.CartItemDto;
import com.ecommerce.orderservice.dto.CreateOrderRequest;
import com.ecommerce.orderservice.dto.OrderItemResponse;
import com.ecommerce.orderservice.dto.OrderResponse;
import com.ecommerce.orderservice.dto.OrderSummaryResponse;
import com.ecommerce.orderservice.dto.RejectOrderRequest;
import com.ecommerce.orderservice.dto.UpdateStatusRequest;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OrderItem;
import com.ecommerce.orderservice.exception.InvalidStatusTransitionException;
import com.ecommerce.orderservice.exception.OrderException;
import com.ecommerce.orderservice.event.DashboardUpdateEvent;
import com.ecommerce.orderservice.exception.OrderNotFoundException;
import com.ecommerce.orderservice.messaging.OrderEventPublisher;
import com.ecommerce.orderservice.repository.OrderRepository;
import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.enums.OrderStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartServiceClient cartServiceClient;
    private final OrderEventPublisher orderEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Create a new order from user's cart (checkout)
     */
    @Transactional
    public OrderResponse createOrder(Long userId, String username, String customerName,
                                     String email, String phone, CreateOrderRequest request, String authHeader) {
        log.info("Creating order for user: {} ({})", username, userId);

        // Fetch cart from cart service
        ApiResponse<CartDto> cartResponse = cartServiceClient.getCart(authHeader);
        if (cartResponse == null || !cartResponse.isSuccess() || cartResponse.getData() == null) {
            throw new OrderException("Unable to fetch cart. Please try again.", "CART_FETCH_ERROR");
        }

        CartDto cart = cartResponse.getData();
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new OrderException("Cannot create order from an empty cart", "EMPTY_CART");
        }

        // Generate order number
        String orderNumber = generateOrderNumber();

        // Create order entity
        Order order = Order.builder()
                .orderNumber(orderNumber)
                .userId(userId)
                .username(username)
                .customerName(customerName)
                .customerEmail(email)
                .customerPhone(request.getContactPhone() != null ? request.getContactPhone() : phone)
                .status(OrderStatus.PENDING)
                .totalAmount(cart.getTotalAmount())
                .totalItems(cart.getItemCount())
                .notes(request.getNotes())
                .pickupTime(request.getPickupTime())
                .build();

        // Add order items from cart
        for (CartItemDto cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .productId(cartItem.getProductId())
                    .productName(cartItem.getProductName())
                    .unitPrice(cartItem.getPrice())
                    .quantity(cartItem.getQuantity())
                    .subtotal(cartItem.getSubtotal())
                    .imageUrl(cartItem.getImageUrl())
                    .unit(cartItem.getUnit())
                    .build();
            order.addItem(orderItem);
        }

        // Save order
        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully: {}", savedOrder.getOrderNumber());

        // Clear the cart after successful order creation
        try {
            cartServiceClient.clearCart(authHeader);
            log.info("Cart cleared for user: {}", username);
        } catch (Exception e) {
            log.warn("Failed to clear cart for user: {}. Cart will be cleared on TTL.", username, e);
        }

        // Publish order created event
        orderEventPublisher.publishOrderCreated(savedOrder);

        // Publish dashboard update event (fires after transaction commits)
        applicationEventPublisher.publishEvent(
                DashboardUpdateEvent.orderCreated(this, savedOrder.getOrderNumber(), savedOrder.getCustomerName()));

        return mapToOrderResponse(savedOrder);
    }

    /**
     * Get order by ID for a specific user
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId, Long userId) {
        log.debug("Fetching order {} for user {}", orderId, userId);

        Order order = orderRepository.findByIdAndUserIdWithItems(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return mapToOrderResponse(order);
    }

    /**
     * Get all orders for a user (paginated)
     */
    @Transactional(readOnly = true)
    public Page<OrderSummaryResponse> getUserOrders(Long userId, Pageable pageable) {
        log.debug("Fetching orders for user {} - page: {}", userId, pageable.getPageNumber());

        Page<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return orders.map(this::mapToOrderSummaryResponse);
    }

    /**
     * Cancel a pending order
     */
    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long userId) {
        log.info("Cancelling order {} for user {}", orderId, userId);

        Order order = orderRepository.findByIdAndUserIdWithItems(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (!order.canBeCancelled()) {
            throw new OrderException(
                    "Order cannot be cancelled. Only PENDING orders can be cancelled.",
                    "ORDER_NOT_CANCELLABLE");
        }

        OrderStatus previousStatus = order.getStatus();
        order.updateStatus(OrderStatus.REJECTED);
        order.setRejectionReason("Cancelled by customer");

        Order savedOrder = orderRepository.save(order);
        log.info("Order {} cancelled successfully", orderId);

        // Publish status changed event
        orderEventPublisher.publishOrderStatusChanged(savedOrder, previousStatus, "Cancelled by customer");

        return mapToOrderResponse(savedOrder);
    }

    // ========== Admin Operations ==========

    /**
     * Get all orders (admin) - paginated with optional status filter
     */
    @Transactional(readOnly = true)
    public Page<OrderSummaryResponse> getAllOrders(OrderStatus status, Pageable pageable) {
        log.debug("Admin: Fetching all orders - status: {}, page: {}", status, pageable.getPageNumber());

        Page<Order> orders;
        if (status != null) {
            orders = orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        } else {
            orders = orderRepository.findAllByOrderByCreatedAtDesc(pageable);
        }

        return orders.map(this::mapToOrderSummaryResponse);
    }

    /**
     * Get order by ID (admin - can see any order)
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderByIdAdmin(Long orderId) {
        log.debug("Admin: Fetching order {}", orderId);

        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return mapToOrderResponse(order);
    }

    /**
     * Update order status (admin)
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, UpdateStatusRequest request) {
        log.info("Admin: Updating order {} status to {}", orderId, request.getStatus());

        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        OrderStatus previousStatus = order.getStatus();
        OrderStatus newStatus = request.getStatus();

        if (!order.canTransitionTo(newStatus)) {
            throw new InvalidStatusTransitionException(previousStatus.name(), newStatus.name());
        }

        order.updateStatus(newStatus);
        if (request.getNotes() != null) {
            String existingNotes = order.getNotes() != null ? order.getNotes() + "\n" : "";
            order.setNotes(existingNotes + "[Admin] " + request.getNotes());
        }

        Order savedOrder = orderRepository.save(order);
        log.info("Order {} status updated: {} -> {}", orderId, previousStatus, newStatus);

        // Publish status changed event
        orderEventPublisher.publishOrderStatusChanged(savedOrder, previousStatus, null);

        // If order is ready, also publish ready event for notification
        if (newStatus == OrderStatus.READY_TO_CLAIM) {
            orderEventPublisher.publishOrderReady(savedOrder);
        }

        // Publish dashboard update event (fires after transaction commits)
        applicationEventPublisher.publishEvent(
                DashboardUpdateEvent.statusChanged(this, savedOrder.getOrderNumber(),
                        savedOrder.getCustomerName(), previousStatus.name(), newStatus.name()));

        return mapToOrderResponse(savedOrder);
    }

    /**
     * Reject order with reason (admin)
     */
    @Transactional
    public OrderResponse rejectOrder(Long orderId, RejectOrderRequest request) {
        log.info("Admin: Rejecting order {} with reason: {}", orderId, request.getReason());

        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        OrderStatus previousStatus = order.getStatus();

        if (!order.canTransitionTo(OrderStatus.REJECTED)) {
            throw new InvalidStatusTransitionException(previousStatus.name(), OrderStatus.REJECTED.name());
        }

        order.updateStatus(OrderStatus.REJECTED);
        order.setRejectionReason(request.getReason());

        Order savedOrder = orderRepository.save(order);
        log.info("Order {} rejected successfully", orderId);

        // Publish status changed event with rejection reason
        orderEventPublisher.publishOrderStatusChanged(savedOrder, previousStatus, request.getReason());

        // Publish dashboard update event (fires after transaction commits)
        applicationEventPublisher.publishEvent(
                DashboardUpdateEvent.orderRejected(this, savedOrder.getOrderNumber(),
                        savedOrder.getCustomerName(), previousStatus.name(), request.getReason()));

        return mapToOrderResponse(savedOrder);
    }

    /**
     * Get order statistics (admin)
     */
    @Transactional(readOnly = true)
    public OrderStatistics getOrderStatistics() {
        log.debug("Admin: Fetching order statistics");

        return OrderStatistics.builder()
                .pendingCount(orderRepository.countByStatus(OrderStatus.PENDING))
                .processingCount(orderRepository.countByStatus(OrderStatus.PROCESSING))
                .readyToClaimCount(orderRepository.countByStatus(OrderStatus.READY_TO_CLAIM))
                .completedCount(orderRepository.countByStatus(OrderStatus.COMPLETED))
                .rejectedCount(orderRepository.countByStatus(OrderStatus.REJECTED))
                .totalCount(orderRepository.count())
                .totalRevenue(orderRepository.sumCompletedRevenue())
                .build();
    }

    /**
     * Get active orders (not COMPLETED/REJECTED) for dashboard
     */
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getActiveOrders() {
        log.debug("Admin: Fetching active orders for dashboard");
        return orderRepository.findActiveOrders().stream()
                .map(this::mapToOrderSummaryResponse)
                .collect(Collectors.toList());
    }

    // ========== Helper Methods ==========

    /**
     * Generate unique order number
     */
    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORD-" + timestamp + "-" + uuid;
    }

    /**
     * Map Order entity to OrderResponse DTO
     */
    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::mapToOrderItemResponse)
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .username(order.getUsername())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .customerPhone(order.getCustomerPhone())
                .status(order.getStatus())
                .statusDescription(order.getStatus().getDescription())
                .totalAmount(order.getTotalAmount())
                .totalItems(order.getTotalItems())
                .notes(order.getNotes())
                .rejectionReason(order.getRejectionReason())
                .pickupTime(order.getPickupTime())
                .items(items)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .processedAt(order.getProcessedAt())
                .readyAt(order.getReadyAt())
                .completedAt(order.getCompletedAt())
                .build();
    }

    /**
     * Map Order entity to OrderSummaryResponse DTO (without items)
     */
    private OrderSummaryResponse mapToOrderSummaryResponse(Order order) {
        return OrderSummaryResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerName(order.getCustomerName())
                .username(order.getUsername())
                .status(order.getStatus())
                .statusDescription(order.getStatus().getDescription())
                .totalAmount(order.getTotalAmount())
                .totalItems(order.getTotalItems())
                .pickupTime(order.getPickupTime())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    /**
     * Map OrderItem entity to OrderItemResponse DTO
     */
    private OrderItemResponse mapToOrderItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .productCode(item.getProductCode())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .imageUrl(item.getImageUrl())
                .unit(item.getUnit())
                .build();
    }

}
