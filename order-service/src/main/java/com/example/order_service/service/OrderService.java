package com.example.order_service.service;

import com.example.order_service.client.ProductClient;
import com.example.order_service.dto.ProductDTO;
import com.example.order_service.entity.Order;
import com.example.order_service.exception.OrderNotFoundException;
import com.example.order_service.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductClient productClient;

    public Order saveOrder(Order order) {

        // Get Product
        ProductDTO product = productClient.getProductById(order.getProductId());

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        if (product.getQuantity() < order.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        // Reduce Product Stock
        productClient.reduceQuantity(order.getProductId(), order.getQuantity());

        // Calculate Total Price
        order.setTotalPrice(product.getPrice() * order.getQuantity());

        // Set Status
        order.setOrderStatus("PLACED");

        return orderRepository.save(order);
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