package com.ecommerce.cartservice.client;

import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "CATALOG-SERVICE", fallback = CatalogServiceClientFallback.class)
public interface CatalogServiceClient {

    @GetMapping("/catalog/products/{id}")
    ApiResponse<ProductDto> getProductById(@PathVariable("id") Long id);
}
