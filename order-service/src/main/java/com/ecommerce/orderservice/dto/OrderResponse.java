package com.ecommerce.orderservice.dto;

import com.ecommerce.shared.enums.OrderStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderResponse {

    private Long id;
    private String orderNumber;
    private Long userId;
    private String username;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private OrderStatus status;
    private String statusDescription;
    private BigDecimal totalAmount;
    private Integer totalItems;
    private String notes;
    private String rejectionReason;
    private LocalDateTime pickupTime;
    private List<OrderItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime processedAt;
    private LocalDateTime readyAt;
    private LocalDateTime completedAt;
}
