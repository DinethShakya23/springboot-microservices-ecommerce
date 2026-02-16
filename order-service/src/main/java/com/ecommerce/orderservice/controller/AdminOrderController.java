package com.ecommerce.orderservice.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.ecommerce.orderservice.dto.OrderResponse;
import com.ecommerce.orderservice.dto.OrderSummaryResponse;
import com.ecommerce.orderservice.dto.RejectOrderRequest;
import com.ecommerce.orderservice.dto.UpdateStatusRequest;
import com.ecommerce.orderservice.service.OrderService;
import com.ecommerce.orderservice.service.OrderStatistics;
import com.ecommerce.orderservice.service.SseEmitterManager;
import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.enums.OrderStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/orders/admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Orders", description = "Order management endpoints for administrators")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;
    private final SseEmitterManager sseEmitterManager;

    @GetMapping
    @Operation(summary = "List all orders", description = "Retrieves all orders with optional status filter (admin only)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Orders retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "403",
                description = "Forbidden - Admin role required")
    })
    public ResponseEntity<ApiResponse<Page<OrderSummaryResponse>>> getAllOrders(
            @Parameter(description = "Filter by order status") @RequestParam(required = false) OrderStatus status,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        log.debug("GET /orders/admin - Status: {}, Page: {}", status, page);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<OrderSummaryResponse> orders = orderService.getAllOrders(status, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details", description = "Retrieves details of any order (admin only)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Order retrieved successfully",
                content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "403",
                description = "Forbidden - Admin role required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Order not found")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        
        log.debug("GET /orders/admin/{}", id);
        
        OrderResponse order = orderService.getOrderByIdAdmin(id);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update order status", description = "Updates the status of an order (admin only)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Order status updated successfully",
                content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "400",
                description = "Invalid status transition"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "403",
                description = "Forbidden - Admin role required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Order not found")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @Parameter(description = "Order ID") @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {
        
        log.info("PUT /orders/admin/{}/status - New status: {}", id, request.getStatus());
        
        OrderResponse order = orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success(order, "Order status updated successfully"));
    }

    @PutMapping("/{id}/reject")
    @Operation(summary = "Reject order", description = "Rejects an order with a reason (admin only)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Order rejected successfully",
                content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "400",
                description = "Invalid status transition or missing reason"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "403",
                description = "Forbidden - Admin role required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Order not found")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> rejectOrder(
            @Parameter(description = "Order ID") @PathVariable Long id,
            @Valid @RequestBody RejectOrderRequest request) {
        
        log.info("PUT /orders/admin/{}/reject - Reason: {}", id, request.getReason());
        
        OrderResponse order = orderService.rejectOrder(id, request);
        return ResponseEntity.ok(ApiResponse.success(order, "Order rejected successfully"));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get order statistics", description = "Retrieves order count statistics by status (admin only)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Statistics retrieved successfully",
                content = @Content(schema = @Schema(implementation = OrderStatistics.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "403",
                description = "Forbidden - Admin role required")
    })
    public ResponseEntity<ApiResponse<OrderStatistics>> getOrderStatistics() {
        log.debug("GET /orders/admin/statistics");
        
        OrderStatistics statistics = orderService.getOrderStatistics();
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    @GetMapping("/dashboard-orders")
    @Operation(summary = "Get active orders for dashboard", description = "Retrieves active orders (not completed/rejected) sorted by priority")
    public ResponseEntity<ApiResponse<java.util.List<OrderSummaryResponse>>> getDashboardOrders() {
        log.debug("GET /orders/admin/dashboard-orders");
        java.util.List<OrderSummaryResponse> orders = orderService.getActiveOrders();
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @GetMapping("/dashboard-stream")
    @Operation(summary = "Stream dashboard updates via SSE", description = "Server-Sent Events stream for real-time dashboard updates")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "SSE stream established"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "403",
                description = "Forbidden - Admin role required")
    })
    public SseEmitter streamDashboardUpdates(
            @Parameter(description = "Authentication token (for SSE - EventSource can't set headers)") 
            @RequestParam(required = false) String token) {
        log.info("GET /orders/admin/dashboard-stream - New SSE connection");
        SseEmitter emitter = sseEmitterManager.createEmitter();
        
        // Send initial data immediately so admin sees current state
        try {
            java.util.List<OrderSummaryResponse> orders = orderService.getActiveOrders();
            com.ecommerce.orderservice.service.OrderStatistics statistics = orderService.getOrderStatistics();

            java.util.Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("eventType", "INITIAL");
            payload.put("orders", orders);
            payload.put("statistics", statistics);
            payload.put("timestamp", System.currentTimeMillis());

            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                    .findAndRegisterModules();
            String jsonData = mapper.writeValueAsString(payload);
            emitter.send(SseEmitter.event()
                    .name("dashboard-update")
                    .data(jsonData, org.springframework.http.MediaType.APPLICATION_JSON));
        } catch (Exception e) {
            log.error("Error sending initial SSE data: {}", e.getMessage());
            emitter.completeWithError(e);
        }
        
        return emitter;
    }
}
