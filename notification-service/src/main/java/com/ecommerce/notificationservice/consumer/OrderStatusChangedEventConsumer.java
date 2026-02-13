package com.ecommerce.notificationservice.consumer;

import com.ecommerce.notificationservice.dto.OrderStatusChangedEvent;
import com.ecommerce.notificationservice.service.NotificationService;
import com.ecommerce.shared.enums.NotificationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderStatusChangedEventConsumer {

    private final NotificationService notificationService;

    @RabbitListener(queues = "order.status-changed.queue")
    public void handleOrderStatusChanged(OrderStatusChangedEvent event) {
        log.info(
                "Received ORDER_STATUS_CHANGED event for order: {}, {} -> {}",
                event.getOrderNumber(),
                event.getPreviousStatus(),
                event.getNewStatus());

        try {
            NotificationType type;
            String title;
            String message;

            String newStatus =
                    event.getNewStatus() != null ? event.getNewStatus().toString() : "";

            switch (newStatus) {
                case "PROCESSING":
                    type = NotificationType.ORDER_PROCESSING;
                    title = "Order Being Prepared";
                    message = String.format("Your order %s is now being prepared.", event.getOrderNumber());
                    break;
                case "READY_TO_CLAIM":
                    // Skip - handled by dedicated OrderReadyEventConsumer to avoid duplicate notifications
                    log.info("Skipping READY_TO_CLAIM in status-changed consumer (handled by OrderReadyEventConsumer)");
                    return;
                case "COMPLETED":
                    type = NotificationType.ORDER_COMPLETED;
                    title = "Order Completed";
                    message = String.format(
                            "Your order %s has been completed. Thank you for shopping with us!",
                            event.getOrderNumber());
                    break;
                case "REJECTED":
                    type = NotificationType.ORDER_REJECTED;
                    title = "Order Cancelled";
                    String reason =
                            event.getReason() != null && !event.getReason().isEmpty()
                                    ? event.getReason()
                                    : "No reason provided";
                    message = String.format(
                            "We're sorry, your order %s has been cancelled. %s", event.getOrderNumber(), reason);
                    break;
                default:
                    log.warn("Unknown status: {} for order: {}", newStatus, event.getOrderNumber());
                    return;
            }

            notificationService.createNotification(event.getUserId(), type, title, message, event.getOrderNumber());

            log.info(
                    "Successfully processed ORDER_STATUS_CHANGED notification for order: {} ({})",
                    event.getOrderNumber(),
                    newStatus);
        } catch (Exception e) {
            log.error("Error processing ORDER_STATUS_CHANGED event for order: {}", event.getOrderNumber(), e);
        }
    }
}
