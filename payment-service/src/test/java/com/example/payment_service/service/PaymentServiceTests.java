package com.example.payment_service.service;

import com.example.payment_service.client.OrderClient;
import com.example.payment_service.dto.OrderDTO;
import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.exception.DuplicatePaymentException;
import com.example.payment_service.exception.OrderNotFoundException;
import com.example.payment_service.exception.PaymentAmountMismatchException;
import com.example.payment_service.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTests {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderClient orderClient;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void createsPendingPaymentAfterValidatingOrderAndAmount() {
        when(orderClient.getOrderById(3L)).thenReturn(new OrderDTO(3L, 25.0));
        when(paymentRepository.findByOrderId(3L)).thenReturn(Optional.empty());
        when(paymentRepository.saveAndFlush(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = paymentService.createPayment(
                new PaymentRequest(3L, 25.0, "CARD")
        );

        assertEquals(3L, payment.getOrderId());
        assertEquals(25.0, payment.getAmount());
        assertEquals("CARD", payment.getPaymentMethod());
        assertEquals("PENDING", payment.getPaymentStatus());
    }

    @Test
    void rejectsPaymentForNonexistentOrder() {
        FeignException.NotFound notFound = mock(FeignException.NotFound.class);
        when(orderClient.getOrderById(99L)).thenThrow(notFound);

        assertThrows(
                OrderNotFoundException.class,
                () -> paymentService.createPayment(
                        new PaymentRequest(99L, 25.0, "CARD")
                )
        );

        verify(paymentRepository, never()).saveAndFlush(any(Payment.class));
    }

    @Test
    void rejectsAmountThatDiffersFromOrderTotal() {
        when(orderClient.getOrderById(3L)).thenReturn(new OrderDTO(3L, 25.0));

        assertThrows(
                PaymentAmountMismatchException.class,
                () -> paymentService.createPayment(
                        new PaymentRequest(3L, 24.99, "CARD")
                )
        );

        verify(paymentRepository, never()).saveAndFlush(any(Payment.class));
    }

    @Test
    void ignoresClientSuppliedSuccessStatusAndCreatesPendingPayment() throws Exception {
        String requestJson = """
                {
                  "orderId": 3,
                  "amount": 25.0,
                  "paymentMethod": "CARD",
                  "paymentStatus": "SUCCESS"
                }
                """;
        PaymentRequest request = new ObjectMapper()
                .readValue(requestJson, PaymentRequest.class);
        when(orderClient.getOrderById(3L)).thenReturn(new OrderDTO(3L, 25.0));
        when(paymentRepository.findByOrderId(3L)).thenReturn(Optional.empty());
        when(paymentRepository.saveAndFlush(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = paymentService.createPayment(request);

        assertEquals("PENDING", payment.getPaymentStatus());
    }

    @Test
    void returnsExistingMatchingPaymentWithoutCreatingADuplicate() {
        Payment existing = payment(3L, 25.0, "CARD");
        when(orderClient.getOrderById(3L)).thenReturn(new OrderDTO(3L, 25.0));
        when(paymentRepository.findByOrderId(3L)).thenReturn(Optional.of(existing));

        Payment result = paymentService.createPayment(
                new PaymentRequest(3L, 25.0, "CARD")
        );

        assertEquals(existing, result);
        verify(paymentRepository, never()).saveAndFlush(any(Payment.class));
    }

    @Test
    void rejectsDifferentDetailsForAnOrderThatAlreadyHasPayment() {
        Payment existing = payment(3L, 25.0, "CARD");
        when(orderClient.getOrderById(3L)).thenReturn(new OrderDTO(3L, 25.0));
        when(paymentRepository.findByOrderId(3L)).thenReturn(Optional.of(existing));

        assertThrows(
                DuplicatePaymentException.class,
                () -> paymentService.createPayment(
                        new PaymentRequest(3L, 25.0, "UPI")
                )
        );
    }

    @Test
    void handlesConcurrentDuplicateInsertByReturningExistingPayment() {
        Payment existing = payment(3L, 25.0, "CARD");
        when(orderClient.getOrderById(3L)).thenReturn(new OrderDTO(3L, 25.0));
        when(paymentRepository.findByOrderId(3L))
                .thenReturn(Optional.empty(), Optional.of(existing));
        when(paymentRepository.saveAndFlush(any(Payment.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate order payment"));

        Payment result = paymentService.createPayment(
                new PaymentRequest(3L, 25.0, "CARD")
        );

        assertEquals(existing, result);
    }

    private Payment payment(Long orderId, Double amount, String method) {
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setPaymentMethod(method);
        payment.setPaymentStatus("PENDING");
        return payment;
    }
}
