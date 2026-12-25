package com.example.payment_service.exception;

public class PaymentAmountMismatchException extends RuntimeException {

    public PaymentAmountMismatchException() {
        super("Payment amount does not match the order total");
    }
}
