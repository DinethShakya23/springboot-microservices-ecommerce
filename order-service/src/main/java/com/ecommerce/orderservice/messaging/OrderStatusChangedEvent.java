package com.ecommerce.orderservice.messaging;

import com.ecommerce.shared.enums.OrderStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event message published when order status changes
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderStatusChangedEvent {

    private Long orderId;
    private String orderNumber;
    private Long userId;
    private String username;
    private String customerName;
    private String customerEmail;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private String reason; // For rejections
    private LocalDateTime changedAt;
}
