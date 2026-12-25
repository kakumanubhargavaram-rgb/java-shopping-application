package com.example.payment_service.exception;

public class OrderServiceUnavailableException extends RuntimeException {

    public OrderServiceUnavailableException() {
        super("Order Service is unavailable; payment validation could not be completed");
    }
}
