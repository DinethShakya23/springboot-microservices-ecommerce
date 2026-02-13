package com.ecommerce.cartservice.client;

import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.dto.ProductDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CatalogServiceClientFallback implements CatalogServiceClient {

    @Override
    public ApiResponse<ProductDto> getProductById(Long id) {
        log.warn("Fallback: Unable to fetch product with id {}. Catalog service may be unavailable.", id);
        return ApiResponse.error("Catalog service is currently unavailable");
    }
}
