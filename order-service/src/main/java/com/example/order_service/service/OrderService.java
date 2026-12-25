package com.example.order_service.service;

import com.example.order_service.client.ProductClient;
import com.example.order_service.client.PaymentClient;
import com.example.order_service.dto.ProductDTO;
import com.example.order_service.dto.PaymentCreationRequest;
import com.example.order_service.entity.Order;
import com.example.order_service.exception.InsufficientStockException;
import com.example.order_service.exception.OrderNotFoundException;
import com.example.order_service.exception.PaymentCreationException;
import com.example.order_service.exception.ProductNotFoundException;
import com.example.order_service.exception.ProductServiceUnavailableException;
import com.example.order_service.repository.OrderRepository;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductClient productClient;

    @Autowired
    private PaymentClient paymentClient;

    public Order saveOrder(Order order) {

        ProductDTO product;
        try {
            product = productClient.getProductById(order.getProductId());
        } catch (FeignException.NotFound exception) {
            throw new ProductNotFoundException(order.getProductId());
        } catch (FeignException exception) {
            throw new ProductServiceUnavailableException();
        }

        if (product == null) {
            throw new ProductNotFoundException(order.getProductId());
        }

        if (product.getPrice() == null || product.getQuantity() == null) {
            throw new ProductServiceUnavailableException();
        }

        if (product.getQuantity() < order.getQuantity()) {
            throw new InsufficientStockException();
        }

        try {
            productClient.reduceQuantity(order.getProductId(), order.getQuantity());
        } catch (FeignException.NotFound exception) {
            throw new ProductNotFoundException(order.getProductId());
        } catch (FeignException exception) {
            throw new ProductServiceUnavailableException();
        }

        order.setTotalPrice(product.getPrice() * order.getQuantity());
        order.setOrderStatus("PLACED");

        Order savedOrder = orderRepository.save(order);

        try {
            paymentClient.createPayment(
                    new PaymentCreationRequest(
                            savedOrder.getId(),
                            savedOrder.getTotalPrice(),
                            "UNSELECTED"
                    )
            );
        } catch (FeignException exception) {
            throw new PaymentCreationException(savedOrder.getId(), exception.status());
        }

        return savedOrder;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException("Order with id " + id + " not found"));
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}