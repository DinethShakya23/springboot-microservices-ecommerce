package com.ecommerce.notificationservice.consumer;

import com.ecommerce.notificationservice.dto.OrderCreatedEvent;
import com.ecommerce.notificationservice.service.NotificationService;
import com.ecommerce.shared.enums.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedEventConsumer {

    private final NotificationService notificationService;

    @RabbitListener(queues = "order.created.queue")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received ORDER_CREATED event for order: {}, user: {}", event.getOrderNumber(), event.getUserId());

        try {
            String title = "Order Confirmed";
            String message = String.format(
                    "Your order %s has been placed successfully. Total: Rs. %s",
                    event.getOrderNumber(), event.getTotalAmount());

            notificationService.createNotification(
                    event.getUserId(), NotificationType.ORDER_CREATED, title, message, event.getOrderNumber());

            log.info("Successfully processed ORDER_CREATED notification for order: {}", event.getOrderNumber());
        } catch (Exception e) {
            log.error("Error processing ORDER_CREATED event for order: {}", event.getOrderNumber(), e);
        }
    }
}
