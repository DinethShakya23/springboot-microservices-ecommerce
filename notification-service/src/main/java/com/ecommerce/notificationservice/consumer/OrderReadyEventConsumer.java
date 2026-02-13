package com.ecommerce.notificationservice.consumer;

import com.ecommerce.notificationservice.dto.OrderReadyEvent;
import com.ecommerce.notificationservice.service.NotificationService;
import com.ecommerce.shared.enums.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderReadyEventConsumer {

    private final NotificationService notificationService;

    @RabbitListener(queues = "order.ready.queue")
    public void handleOrderReady(OrderReadyEvent event) {
        log.info("Received ORDER_READY event for order: {}, user: {}", event.getOrderNumber(), event.getUserId());

        try {
            String title = "Order Ready for Pickup!";
            String message = String.format(
                    "Great news! Your order %s is ready for pickup at Hansagiri Grocery Shop.", event.getOrderNumber());

            notificationService.createNotification(
                    event.getUserId(), NotificationType.ORDER_READY, title, message, event.getOrderNumber());

            log.info("Successfully processed ORDER_READY notification for order: {}", event.getOrderNumber());
        } catch (Exception e) {
            log.error("Error processing ORDER_READY event for order: {}", event.getOrderNumber(), e);
        }
    }
}
