package com.example.order_service.exception;

import org.springframework.http.HttpStatus;

public class PaymentCreationException extends RuntimeException {

    private final Long orderId;
    private final HttpStatus httpStatus;

    public PaymentCreationException(Long orderId, int upstreamStatus) {
        super("Order " + orderId
                + " was saved, but Payment Service did not confirm payment creation.");
        this.orderId = orderId;
        this.httpStatus = upstreamStatus == 503 || upstreamStatus <= 0
                ? HttpStatus.SERVICE_UNAVAILABLE
                : HttpStatus.BAD_GATEWAY;
    }

    public Long getOrderId() {
        return orderId;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
