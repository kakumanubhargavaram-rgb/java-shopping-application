package com.example.order_service.controller;

import com.example.order_service.config.SecurityConfig;
import com.example.order_service.exception.InsufficientStockException;
import com.example.order_service.exception.PaymentCreationException;
import com.example.order_service.exception.ProductNotFoundException;
import com.example.order_service.security.JwtAuthenticationFilter;
import com.example.order_service.security.JwtUtil;
import com.example.order_service.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(OrderController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@EnableWebSecurity
class OrderSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    void rejectsOrderCreationWhenJwtIsMissing() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsOrderCreationWhenJwtIsInvalid() throws Exception {
        when(jwtUtil.validateToken("invalid-token")).thenReturn(false);

        mockMvc.perform(post("/orders")
                        .header("Authorization", "Bearer invalid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void reportsPaymentServiceFailureWithoutReturningOrderSuccess() throws Exception {
        allowValidToken();
        when(orderService.saveOrder(any()))
                .thenThrow(new PaymentCreationException(41L, 503));

        mockMvc.perform(validOrderRequest())
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.orderId").value(41));
    }

    @Test
    void mapsUnknownProductToNotFound() throws Exception {
        allowValidToken();
        when(orderService.saveOrder(any())).thenThrow(new ProductNotFoundException(7L));

        mockMvc.perform(validOrderRequest())
                .andExpect(status().isNotFound());
    }

    @Test
    void mapsInsufficientStockToConflict() throws Exception {
        allowValidToken();
        when(orderService.saveOrder(any())).thenThrow(new InsufficientStockException());

        mockMvc.perform(validOrderRequest())
                .andExpect(status().isConflict());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
    validOrderRequest() {
        return post("/orders")
                .header("Authorization", "Bearer valid-token")
                .with(SecurityMockMvcRequestPostProcessors.user("test-user"))
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "userId": 3,
                          "productId": 7,
                          "quantity": 2
                        }
                        """);
    }

    private void allowValidToken() {
        when(jwtUtil.validateToken("valid-token")).thenReturn(true);
        when(jwtUtil.extractUsername("valid-token")).thenReturn("test-user");
    }
}
