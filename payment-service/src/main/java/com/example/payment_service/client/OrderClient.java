package com.example.payment_service.client;

import com.example.payment_service.dto.OrderDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ORDER-SERVICE", configuration = OrderFeignConfig.class)
public interface OrderClient {

    @GetMapping("/orders/{id}")
    OrderDTO getOrderById(@PathVariable Long id);
}
