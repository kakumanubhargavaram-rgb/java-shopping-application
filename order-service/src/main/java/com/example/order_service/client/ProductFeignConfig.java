package com.example.order_service.client;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class ProductFeignConfig {

    @Bean
    public RequestInterceptor forwardAuthorizationHeader() {
        return requestTemplate -> {
            if (!(RequestContextHolder.getRequestAttributes()
                    instanceof ServletRequestAttributes requestAttributes)) {
                return;
            }

            HttpServletRequest request = requestAttributes.getRequest();
            if (request == null) {
                return;
            }

            String authorizationHeader = request.getHeader("Authorization");
            if (authorizationHeader != null
                    && authorizationHeader.startsWith("Bearer ")) {
                requestTemplate.header("Authorization", authorizationHeader);
            }
        };
    }
}
