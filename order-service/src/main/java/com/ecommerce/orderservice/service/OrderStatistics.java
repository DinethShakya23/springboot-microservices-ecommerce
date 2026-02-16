package com.ecommerce.orderservice.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Order statistics for admin dashboard
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderStatistics {

    private long pendingCount;
    private long processingCount;
    private long readyToClaimCount;
    private long completedCount;
    private long rejectedCount;
    private long totalCount;
    private java.math.BigDecimal totalRevenue;
}
