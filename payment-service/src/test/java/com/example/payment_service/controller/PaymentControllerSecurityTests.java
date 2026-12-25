package com.example.payment_service.controller;

import com.example.payment_service.config.SecurityConfig;
import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.exception.DuplicatePaymentException;
import com.example.payment_service.exception.OrderNotFoundException;
import com.example.payment_service.exception.PaymentAmountMismatchException;
import com.example.payment_service.exception.OrderServiceUnavailableException;
import com.example.payment_service.security.JwtAuthenticationFilter;
import com.example.payment_service.security.JwtUtil;
import com.example.payment_service.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@EnableWebSecurity
class PaymentControllerSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService paymentService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    void rejectsPaymentWhenJwtIsMissing() throws Exception {
        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).createPayment(any(PaymentRequest.class));
    }

    @Test
    void rejectsPaymentWhenJwtIsInvalid() throws Exception {
        when(jwtUtil.validateToken("invalid-token")).thenReturn(false);

        mockMvc.perform(post("/payments")
                        .header("Authorization", "Bearer invalid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        verify(paymentService, never()).createPayment(any(PaymentRequest.class));
    }

    @Test
    void reportsValidationErrorsAsBadRequest() throws Exception {
        allowValidToken();

        mockMvc.perform(post("/payments")
                        .header("Authorization", "Bearer valid-token")
                        .with(SecurityMockMvcRequestPostProcessors.user("test-user"))
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderId": 3,
                                  "amount": 25.0,
                                  "paymentMethod": "CRYPTO"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(paymentService, never()).createPayment(any(PaymentRequest.class));
    }

    @Test
    void rejectsNonpositiveOrderId() throws Exception {
        allowValidToken();

        mockMvc.perform(post("/payments")
                        .header("Authorization", "Bearer valid-token")
                        .with(SecurityMockMvcRequestPostProcessors.user("test-user"))
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderId": -3,
                                  "amount": 25.0,
                                  "paymentMethod": "CARD"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(paymentService, never()).createPayment(any(PaymentRequest.class));
    }

    @Test
    void ignoresAttemptToSetSuccessAndReturnsPendingStatus() throws Exception {
        allowValidToken();
        when(paymentService.createPayment(any(PaymentRequest.class)))
                .thenAnswer(invocation -> {
                    PaymentRequest request = invocation.getArgument(0);
                    Payment payment = new Payment();
                    payment.setOrderId(request.getOrderId());
                    payment.setAmount(request.getAmount());
                    payment.setPaymentMethod(request.getPaymentMethod());
                    payment.setPaymentStatus("PENDING");
                    return payment;
                });

        mockMvc.perform(post("/payments")
                        .header("Authorization", "Bearer valid-token")
                        .with(SecurityMockMvcRequestPostProcessors.user("test-user"))
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderId": 3,
                                  "amount": 25.0,
                                  "paymentMethod": "CARD",
                                  "paymentStatus": "SUCCESS"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"));
    }

    @Test
    void mapsMissingOrderToNotFound() throws Exception {
        allowValidToken();
        when(paymentService.createPayment(any(PaymentRequest.class)))
                .thenThrow(new OrderNotFoundException(99L));

        mockMvc.perform(validPaymentRequest())
                .andExpect(status().isNotFound());
    }

    @Test
    void mapsAmountMismatchToUnprocessableEntity() throws Exception {
        allowValidToken();
        when(paymentService.createPayment(any(PaymentRequest.class)))
                .thenThrow(new PaymentAmountMismatchException());

        mockMvc.perform(validPaymentRequest())
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void mapsDuplicateConflictToConflict() throws Exception {
        allowValidToken();
        when(paymentService.createPayment(any(PaymentRequest.class)))
                .thenThrow(new DuplicatePaymentException(3L));

        mockMvc.perform(validPaymentRequest())
                .andExpect(status().isConflict());
    }

    @Test
    void mapsOrderServiceFailureToServiceUnavailable() throws Exception {
        allowValidToken();
        when(paymentService.createPayment(any(PaymentRequest.class)))
                .thenThrow(new OrderServiceUnavailableException());

        mockMvc.perform(validPaymentRequest())
                .andExpect(status().isServiceUnavailable());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
    validPaymentRequest() {
        return post("/payments")
                .header("Authorization", "Bearer valid-token")
                .with(SecurityMockMvcRequestPostProcessors.user("test-user"))
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "orderId": 3,
                          "amount": 25.0,
                          "paymentMethod": "CARD"
                        }
                        """);
    }

    private void allowValidToken() {
        when(jwtUtil.validateToken("valid-token")).thenReturn(true);
        when(jwtUtil.extractUsername("valid-token")).thenReturn("test-user");
    }
}
