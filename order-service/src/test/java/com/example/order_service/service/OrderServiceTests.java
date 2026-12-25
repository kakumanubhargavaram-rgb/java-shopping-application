package com.example.order_service.service;

import com.example.order_service.client.PaymentClient;
import com.example.order_service.client.ProductClient;
import com.example.order_service.dto.PaymentCreationRequest;
import com.example.order_service.dto.ProductDTO;
import com.example.order_service.entity.Order;
import com.example.order_service.exception.InsufficientStockException;
import com.example.order_service.exception.PaymentCreationException;
import com.example.order_service.exception.ProductNotFoundException;
import com.example.order_service.repository.OrderRepository;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class OrderServiceTests {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductClient productClient;

    @Mock
    private PaymentClient paymentClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createsOrderAndPendingPaymentForSavedOrderId() {
        Order order = order(2);
        when(productClient.getProductById(7L))
                .thenReturn(new ProductDTO(7L, "Item", "Description", 12.5, 5));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(41L);
            return savedOrder;
        });

        Order savedOrder = orderService.saveOrder(order);

        assertEquals(41L, savedOrder.getId());
        assertEquals(25.0, savedOrder.getTotalPrice());
        assertEquals("PLACED", savedOrder.getOrderStatus());

        ArgumentCaptor<PaymentCreationRequest> paymentCaptor =
                ArgumentCaptor.forClass(PaymentCreationRequest.class);
        verify(paymentClient).createPayment(paymentCaptor.capture());
        assertEquals(41L, paymentCaptor.getValue().getOrderId());
        assertEquals(25.0, paymentCaptor.getValue().getAmount());
        assertEquals("UNSELECTED", paymentCaptor.getValue().getPaymentMethod());
        verify(productClient).reduceQuantity(7L, 2);
    }

    @Test
    void rejectsUnknownProductWithoutSavingOrderOrCreatingPayment() {
        FeignException.NotFound notFound = mock(FeignException.NotFound.class);
        when(productClient.getProductById(7L)).thenThrow(notFound);

        assertThrows(
                ProductNotFoundException.class,
                () -> orderService.saveOrder(order(1))
        );

        verify(orderRepository, never()).save(any(Order.class));
        verify(paymentClient, never()).createPayment(any());
    }

    @Test
    void rejectsInsufficientStockBeforeReducingOrSaving() {
        when(productClient.getProductById(7L))
                .thenReturn(new ProductDTO(7L, "Item", "Description", 12.5, 1));

        assertThrows(
                InsufficientStockException.class,
                () -> orderService.saveOrder(order(2))
        );

        verify(productClient, never()).reduceQuantity(any(), any());
        verify(orderRepository, never()).save(any(Order.class));
        verify(paymentClient, never()).createPayment(any());
    }

    @Test
    void reportsPaymentServiceFailureInsteadOfReturningOrderAsSuccessful() {
        when(productClient.getProductById(7L))
                .thenReturn(new ProductDTO(7L, "Item", "Description", 12.5, 5));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(41L);
            return savedOrder;
        });
        FeignException unavailable = mock(FeignException.class);
        when(unavailable.status()).thenReturn(503);
        doThrow(unavailable).when(paymentClient).createPayment(any());

        PaymentCreationException exception = assertThrows(
                PaymentCreationException.class,
                () -> orderService.saveOrder(order(2))
        );

        assertEquals(41L, exception.getOrderId());
        assertEquals(503, exception.getHttpStatus().value());
    }

    private Order order(Integer quantity) {
        Order order = new Order();
        order.setUserId(3L);
        order.setProductId(7L);
        order.setQuantity(quantity);
        return order;
    }
}
