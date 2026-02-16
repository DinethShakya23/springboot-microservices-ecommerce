package com.ecommerce.orderservice.event;

import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import com.ecommerce.orderservice.dto.OrderSummaryResponse;
import com.ecommerce.orderservice.repository.OrderRepository;
import com.ecommerce.orderservice.service.OrderStatistics;
import com.ecommerce.orderservice.service.SseEmitterManager;
import com.ecommerce.shared.enums.OrderStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Listens for DashboardUpdateEvent AFTER the transaction commits,
 * then broadcasts updated order data + event metadata to all SSE clients.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DashboardUpdateListener {

    private final OrderRepository orderRepository;
    private final SseEmitterManager sseEmitterManager;

    @Async
    @TransactionalEventListener
    public void onDashboardUpdate(DashboardUpdateEvent event) {
        log.info("Dashboard update event received (post-commit): type={}, order={}, customer={}",
                event.getEventType(), event.getOrderNumber(), event.getCustomerName());
        try {
            // Build active orders list
            List<OrderSummaryResponse> activeOrders = orderRepository.findActiveOrders()
                    .stream()
                    .map(order -> OrderSummaryResponse.builder()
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
                            .build())
                    .toList();

            // Build statistics
            OrderStatistics statistics = OrderStatistics.builder()
                    .pendingCount(orderRepository.countByStatus(OrderStatus.PENDING))
                    .processingCount(orderRepository.countByStatus(OrderStatus.PROCESSING))
                    .readyToClaimCount(orderRepository.countByStatus(OrderStatus.READY_TO_CLAIM))
                    .completedCount(orderRepository.countByStatus(OrderStatus.COMPLETED))
                    .rejectedCount(orderRepository.countByStatus(OrderStatus.REJECTED))
                    .totalCount(orderRepository.count())
                    .totalRevenue(orderRepository.sumCompletedRevenue())
                    .build();

            // Broadcast with metadata
            sseEmitterManager.broadcastDashboardUpdate(activeOrders, statistics, event);
            log.info("Dashboard SSE broadcast completed. {} active orders sent.", activeOrders.size());
        } catch (Exception e) {
            log.error("Error broadcasting dashboard update after commit: {}", e.getMessage(), e);
        }
    }
}
