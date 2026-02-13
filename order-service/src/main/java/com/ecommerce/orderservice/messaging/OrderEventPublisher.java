package com.ecommerce.orderservice.messaging;

import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.shared.enums.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${order.exchange.name}")
    private String orderExchange;

    @Value("${order.routing-key.created}")
    private String orderCreatedRoutingKey;

    @Value("${order.routing-key.status-changed}")
    private String orderStatusChangedRoutingKey;

    @Value("${order.routing-key.ready}")
    private String orderReadyRoutingKey;

    /**
     * Publish order created event
     */
    public void publishOrderCreated(Order order) {
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .username(order.getUsername())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .customerPhone(order.getCustomerPhone())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .totalItems(order.getTotalItems())
                .createdAt(order.getCreatedAt())
                .build();

        try {
            rabbitTemplate.convertAndSend(orderExchange, orderCreatedRoutingKey, event);
            log.info("Published order.created event for order: {}", order.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to publish order.created event for order: {}", order.getOrderNumber(), e);
        }
    }

    /**
     * Publish order status changed event
     */
    public void publishOrderStatusChanged(Order order, OrderStatus previousStatus, String reason) {
        OrderStatusChangedEvent event = OrderStatusChangedEvent.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .username(order.getUsername())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .previousStatus(previousStatus)
                .newStatus(order.getStatus())
                .reason(reason)
                .changedAt(LocalDateTime.now())
                .build();

        try {
            rabbitTemplate.convertAndSend(orderExchange, orderStatusChangedRoutingKey, event);
            log.info("Published order.status.changed event for order: {} ({} -> {})",
                    order.getOrderNumber(), previousStatus, order.getStatus());
        } catch (Exception e) {
            log.error("Failed to publish order.status.changed event for order: {}", order.getOrderNumber(), e);
        }
    }

    /**
     * Publish order ready event (for customer notification)
     */
    public void publishOrderReady(Order order) {
        OrderReadyEvent event = OrderReadyEvent.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .username(order.getUsername())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .customerPhone(order.getCustomerPhone())
                .totalAmount(order.getTotalAmount())
                .totalItems(order.getTotalItems())
                .readyAt(order.getReadyAt())
                .build();

        try {
            rabbitTemplate.convertAndSend(orderExchange, orderReadyRoutingKey, event);
            log.info("Published order.ready event for order: {}", order.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to publish order.ready event for order: {}", order.getOrderNumber(), e);
        }
    }
}
