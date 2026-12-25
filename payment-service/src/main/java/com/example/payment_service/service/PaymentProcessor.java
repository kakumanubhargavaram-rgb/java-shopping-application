package com.example.payment_service.service;

public interface PaymentProcessor {

    PaymentProcessingResult process(PaymentIntent paymentIntent);

    record PaymentIntent(Long paymentId, Double amount, String paymentMethod) {
    }

    record PaymentProcessingResult(String providerReference, boolean confirmed) {
    }
}
