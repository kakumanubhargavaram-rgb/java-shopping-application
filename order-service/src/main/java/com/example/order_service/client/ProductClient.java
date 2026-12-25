package com.example.order_service.client;

import com.example.order_service.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "PRODUCT-SERVICE", configuration = ProductFeignConfig.class)
public interface ProductClient {

    @GetMapping("/products/{id}")
    ProductDTO getProductById(@PathVariable Long id);

    @PutMapping("/products/{id}/reduce/{quantity}")
    ProductDTO reduceQuantity(@PathVariable Long id,
                              @PathVariable Integer quantity);
}