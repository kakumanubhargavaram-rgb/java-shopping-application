package com.example.order_service.client;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductFeignConfigTests {

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void forwardsIncomingBearerToken() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer test-token");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate template = new RequestTemplate();

        RequestInterceptor interceptor =
                new ProductFeignConfig().forwardAuthorizationHeader();
        interceptor.apply(template);

        assertEquals(
                "Bearer test-token",
                template.headers().get("Authorization").iterator().next()
        );
    }

    @Test
    void toleratesCallsWithoutServletRequestContext() {
        RequestContextHolder.resetRequestAttributes();
        RequestTemplate template = new RequestTemplate();

        RequestInterceptor interceptor =
                new ProductFeignConfig().forwardAuthorizationHeader();

        assertDoesNotThrow(() -> interceptor.apply(template));
    }
}
