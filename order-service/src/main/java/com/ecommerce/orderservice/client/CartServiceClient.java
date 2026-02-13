package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.dto.CartDto;
import com.ecommerce.shared.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "CART-SERVICE", fallback = CartServiceClientFallback.class)
public interface CartServiceClient {

    @GetMapping("/cart")
    ApiResponse<CartDto> getCart(@RequestHeader("Authorization") String authHeader);

    @DeleteMapping("/cart")
    ApiResponse<Void> clearCart(@RequestHeader("Authorization") String authHeader);
}
