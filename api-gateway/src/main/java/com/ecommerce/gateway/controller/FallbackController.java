package com.ecommerce.gateway.controller;

import com.ecommerce.shared.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/catalog")
    public ResponseEntity<ApiResponse<String>> catalogFallback() {
        ApiResponse<String> response = ApiResponse.<String>builder()
            .success(false)
            .message("Catalog service is temporarily unavailable. Please try again later.")
            .data("Service temporarily down")
            .build();
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                           .body(response);
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<String>> usersFallback() {
        ApiResponse<String> response = ApiResponse.<String>builder()
            .success(false)
            .message("User service is temporarily unavailable. Please try again later.")
            .data("Service temporarily down")
            .build();
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                           .body(response);
    }

    @GetMapping("/cart")
    public ResponseEntity<ApiResponse<String>> cartFallback() {
        ApiResponse<String> response = ApiResponse.<String>builder()
            .success(false)
            .message("Cart service is temporarily unavailable. Please try again later.")
            .data("Service temporarily down")
            .build();
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                           .body(response);
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<String>> ordersFallback() {
        ApiResponse<String> response = ApiResponse.<String>builder()
            .success(false)
            .message("Order service is temporarily unavailable. Please try again later.")
            .data("Service temporarily down")
            .build();
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                           .body(response);
    }

    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<String>> notificationsFallback() {
        ApiResponse<String> response = ApiResponse.<String>builder()
            .success(false)
            .message("Notification service is temporarily unavailable. Please try again later.")
            .data("Service temporarily down")
            .build();
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                           .body(response);
    }
}