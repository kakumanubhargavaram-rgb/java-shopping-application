package com.example.payment_service.service;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.client.OrderClient;
import com.example.payment_service.dto.OrderDTO;
import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.exception.DuplicatePaymentException;
import com.example.payment_service.exception.OrderNotFoundException;
import com.example.payment_service.exception.OrderServiceUnavailableException;
import com.example.payment_service.exception.PaymentAmountMismatchException;
import com.example.payment_service.exception.PaymentNotFoundException;
import com.example.payment_service.repository.PaymentRepository;
import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderClient orderClient;

    public Payment createPayment(PaymentRequest request) {
        OrderDTO order;
        try {
            order = orderClient.getOrderById(request.getOrderId());
        } catch (FeignException.NotFound exception) {
            throw new OrderNotFoundException(request.getOrderId());
        } catch (FeignException exception) {
            throw new OrderServiceUnavailableException();
        }

        if (order == null || order.getTotalPrice() == null) {
            throw new OrderServiceUnavailableException();
        }

        if (!sameAmount(request.getAmount(), order.getTotalPrice())) {
            throw new PaymentAmountMismatchException();
        }

        String paymentMethod = request.getPaymentMethod().toUpperCase(Locale.ROOT);
        Optional<Payment> existingPayment =
                paymentRepository.findByOrderId(request.getOrderId());
        if (existingPayment.isPresent()) {
            return existingOrConflict(
                    existingPayment.get(),
                    request.getAmount(),
                    paymentMethod,
                    request.getOrderId()
            );
        }

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus("PENDING");

        try {
            return paymentRepository.saveAndFlush(payment);
        } catch (DataIntegrityViolationException exception) {
            return paymentRepository.findByOrderId(request.getOrderId())
                    .map(existing -> existingOrConflict(
                            existing,
                            request.getAmount(),
                            paymentMethod,
                            request.getOrderId()
                    ))
                    .orElseThrow(() -> exception);
        }
    }


    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }


    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new PaymentNotFoundException("Payment with id " + id + " not found"));
    }


    public void deletePayment(Long id) {
        paymentRepository.deleteById(id);
    }

    private Payment existingOrConflict(
            Payment existing,
            Double amount,
            String paymentMethod,
            Long orderId
    ) {
        if (sameAmount(existing.getAmount(), amount)
                && paymentMethod.equals(existing.getPaymentMethod())) {
            return existing;
        }
        throw new DuplicatePaymentException(orderId);
    }

    private boolean sameAmount(Double left, Double right) {
        return left != null
                && right != null
                && BigDecimal.valueOf(left).compareTo(BigDecimal.valueOf(right)) == 0;
    }
}