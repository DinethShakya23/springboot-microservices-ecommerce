package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.dto.CreateOrderRequest;
import com.ecommerce.orderservice.dto.OrderResponse;
import com.ecommerce.orderservice.dto.OrderSummaryResponse;
import com.ecommerce.orderservice.service.OrderService;
import com.ecommerce.shared.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Customer Orders", description = "Order management endpoints for customers")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create order from cart", description = "Creates a new order from the user's shopping cart (checkout)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Order created successfully",
                content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "400",
                description = "Invalid request or empty cart"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            HttpServletRequest request,
            @Valid @RequestBody(required = false) CreateOrderRequest createOrderRequest) {
        
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        String firstName = (String) request.getAttribute("firstName");
        String lastName = (String) request.getAttribute("lastName");
        String email = (String) request.getAttribute("email");
        String phone = (String) request.getAttribute("phoneNumber");
        String authHeader = request.getHeader("Authorization");

        String customerName = (firstName != null ? firstName : "") + 
                            (lastName != null ? " " + lastName : "");
        customerName = customerName.trim().isEmpty() ? username : customerName.trim();

        CreateOrderRequest orderRequest = createOrderRequest != null ? createOrderRequest : new CreateOrderRequest();

        log.info("POST /orders - User: {} ({})", username, userId);
        
        OrderResponse order = orderService.createOrder(
                userId, username, customerName, email, phone, orderRequest, authHeader);
        
        return ResponseEntity.ok(ApiResponse.success(order, "Order created successfully"));
    }

    @GetMapping
    @Operation(summary = "Get user's orders", description = "Retrieves all orders for the authenticated user (paginated)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Orders retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required")
    })
    public ResponseEntity<ApiResponse<Page<OrderSummaryResponse>>> getUserOrders(
            HttpServletRequest request,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {
        
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        
        log.debug("GET /orders - User: {} - Page: {}", username, page);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<OrderSummaryResponse> orders = orderService.getUserOrders(userId, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details", description = "Retrieves details of a specific order")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Order retrieved successfully",
                content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Order not found")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            HttpServletRequest request,
            @Parameter(description = "Order ID") @PathVariable Long id) {
        
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        
        log.debug("GET /orders/{} - User: {}", id, username);
        
        OrderResponse order = orderService.getOrderById(id, userId);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel order", description = "Cancels a pending order")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Order cancelled successfully",
                content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "400",
                description = "Order cannot be cancelled"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Order not found")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            HttpServletRequest request,
            @Parameter(description = "Order ID") @PathVariable Long id) {
        
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        
        log.info("POST /orders/{}/cancel - User: {}", id, username);
        
        OrderResponse order = orderService.cancelOrder(id, userId);
        return ResponseEntity.ok(ApiResponse.success(order, "Order cancelled successfully"));
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if the order service is running")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Order service is running", "OK"));
    }
}
