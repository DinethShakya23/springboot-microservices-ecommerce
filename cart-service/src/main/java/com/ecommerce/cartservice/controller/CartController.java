package com.ecommerce.cartservice.controller;

import com.ecommerce.cartservice.dto.AddToCartRequest;
import com.ecommerce.cartservice.dto.CartResponse;
import com.ecommerce.cartservice.dto.UpdateQuantityRequest;
import com.ecommerce.cartservice.service.CartService;
import com.ecommerce.shared.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Cart", description = "Shopping cart management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get user's cart", description = "Retrieves the current user's shopping cart")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Cart retrieved successfully",
                content = @Content(schema = @Schema(implementation = CartResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required")
    })
    public ResponseEntity<ApiResponse<CartResponse>> getCart(Principal principal) {
        String userId = principal.getName();
        log.debug("GET /cart - User: {}", userId);
        CartResponse cart = cartService.getCart(userId);
        return ResponseEntity.ok(ApiResponse.success(cart));
    }

    @PostMapping("/items")
    @Operation(summary = "Add item to cart", description = "Adds a product to the user's shopping cart")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Item added to cart successfully",
                content = @Content(schema = @Schema(implementation = CartResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ApiResponse<CartResponse>> addItemToCart(
            Principal principal, @Valid @RequestBody AddToCartRequest request) {
        String userId = principal.getName();
        log.debug("POST /cart/items - User: {}, ProductId: {}", userId, request.getProductId());
        CartResponse cart = cartService.addItemToCart(userId, request);
        return ResponseEntity.ok(ApiResponse.success(cart, "Item added to cart successfully"));
    }

    @PutMapping("/items/{productId}")
    @Operation(
            summary = "Update item quantity",
            description = "Updates the quantity of a product in the user's cart")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Item quantity updated successfully",
                content = @Content(schema = @Schema(implementation = CartResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Product not found in cart")
    })
    public ResponseEntity<ApiResponse<CartResponse>> updateItemQuantity(
            Principal principal,
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Valid @RequestBody UpdateQuantityRequest request) {
        String userId = principal.getName();
        log.debug("PUT /cart/items/{} - User: {}, New Quantity: {}", productId, userId, request.getQuantity());
        CartResponse cart = cartService.updateItemQuantity(userId, productId, request);
        return ResponseEntity.ok(ApiResponse.success(cart, "Item quantity updated successfully"));
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove item from cart", description = "Removes a product from the user's cart")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Item removed from cart successfully",
                content = @Content(schema = @Schema(implementation = CartResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Product not found in cart")
    })
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            Principal principal, @Parameter(description = "Product ID") @PathVariable Long productId) {
        String userId = principal.getName();
        log.debug("DELETE /cart/items/{} - User: {}", productId, userId);
        CartResponse cart = cartService.removeItem(userId, productId);
        return ResponseEntity.ok(ApiResponse.success(cart, "Item removed from cart successfully"));
    }

    @DeleteMapping
    @Operation(summary = "Clear cart", description = "Removes all items from the user's cart")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cart cleared successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required")
    })
    public ResponseEntity<ApiResponse<Void>> clearCart(Principal principal) {
        String userId = principal.getName();
        log.debug("DELETE /cart - User: {}", userId);
        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Cart cleared successfully"));
    }

    @GetMapping("/count")
    @Operation(summary = "Get cart item count", description = "Returns the total number of items in the user's cart")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Cart item count retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "Unauthorized - JWT token required")
    })
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getCartItemCount(Principal principal) {
        String userId = principal.getName();
        log.debug("GET /cart/count - User: {}", userId);
        int count = cartService.getCartItemCount(userId);
        return ResponseEntity.ok(ApiResponse.success(Map.of("count", count)));
    }
}
