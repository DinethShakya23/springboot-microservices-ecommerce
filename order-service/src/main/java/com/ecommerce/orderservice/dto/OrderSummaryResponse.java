package com.ecommerce.orderservice.dto;

import com.ecommerce.shared.enums.OrderStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Summary DTO for order list views (without item details)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderSummaryResponse {

    private Long id;
    private String orderNumber;
    private String customerName;
    private String username;
    private OrderStatus status;
    private String statusDescription;
    private BigDecimal totalAmount;
    private Integer totalItems;
    private LocalDateTime pickupTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
