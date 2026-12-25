package com.example.order_service.client;

import com.example.order_service.dto.PaymentCreationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "PAYMENT-SERVICE", configuration = ProductFeignConfig.class)
public interface PaymentClient {

    @PostMapping("/payments")
    void createPayment(@RequestBody PaymentCreationRequest request);
}
