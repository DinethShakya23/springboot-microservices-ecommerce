package com.ecommerce.gateway.config;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayConfig {

    @Bean
    @Order(-1)
    public GlobalFilter customGlobalFilter() {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().value();
            String method = exchange.getRequest().getMethod().name();
            
            // Log incoming request
            System.out.println("Gateway Request: " + method + " " + path);
            
            return chain.filter(exchange).then(Mono.fromRunnable(() -> {
                // Log outgoing response
                int statusCode = exchange.getResponse().getStatusCode() != null 
                    ? exchange.getResponse().getStatusCode().value() 
                    : 0;
                System.out.println("Gateway Response: " + statusCode + " for " + method + " " + path);
            }));
        };
    }
}