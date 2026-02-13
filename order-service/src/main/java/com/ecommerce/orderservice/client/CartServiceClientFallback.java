package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.dto.CartDto;
import com.ecommerce.shared.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CartServiceClientFallback implements CartServiceClient {

    @Override
    public ApiResponse<CartDto> getCart(String authHeader) {
        log.warn("Fallback: Unable to fetch cart. Cart service may be unavailable.");
        return ApiResponse.error("Cart service is currently unavailable");
    }

    @Override
    public ApiResponse<Void> clearCart(String authHeader) {
        log.warn("Fallback: Unable to clear cart. Cart service may be unavailable.");
        return ApiResponse.error("Cart service is currently unavailable");
    }
}
