package com.ecommerce.cartservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart/health")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Health", description = "Health check endpoints")
public class CartHealthController {

    private final RedisConnectionFactory redisConnectionFactory;

    @GetMapping
    @Operation(summary = "Health check", description = "Check if the cart service is running")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "cart-service");
        health.put("timestamp", LocalDateTime.now().toString());

        // Check Redis connection
        try {
            redisConnectionFactory.getConnection().ping();
            health.put("redis", "UP");
        } catch (Exception e) {
            log.error("Redis health check failed: {}", e.getMessage());
            health.put("redis", "DOWN");
            health.put("redisError", e.getMessage());
        }

        return ResponseEntity.ok(health);
    }

    @GetMapping("/ready")
    @Operation(summary = "Readiness check", description = "Check if the cart service is ready to accept requests")
    public ResponseEntity<Map<String, Object>> readiness() {
        Map<String, Object> readiness = new HashMap<>();

        try {
            // Check Redis connection
            redisConnectionFactory.getConnection().ping();
            readiness.put("status", "READY");
            readiness.put("redis", "CONNECTED");
            return ResponseEntity.ok(readiness);
        } catch (Exception e) {
            log.error("Readiness check failed: {}", e.getMessage());
            readiness.put("status", "NOT_READY");
            readiness.put("redis", "DISCONNECTED");
            readiness.put("error", e.getMessage());
            return ResponseEntity.status(503).body(readiness);
        }
    }

    @GetMapping("/live")
    @Operation(summary = "Liveness check", description = "Check if the cart service is alive")
    public ResponseEntity<Map<String, String>> liveness() {
        Map<String, String> liveness = new HashMap<>();
        liveness.put("status", "ALIVE");
        liveness.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(liveness);
    }
}
