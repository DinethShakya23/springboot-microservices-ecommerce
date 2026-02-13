package com.ecommerce.orderservice.dto;

import com.ecommerce.shared.enums.OrderStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateStatusRequest {

    @NotNull(message = "Status is required")
    private OrderStatus status;

    private String notes;
}
