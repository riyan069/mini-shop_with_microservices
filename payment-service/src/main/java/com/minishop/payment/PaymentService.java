package com.minishop.payment;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repo;

    public Payment process(Long orderId, double amount) {
        // same order twice must never charge twice
        return repo.findByOrderId(orderId).orElseGet(() -> {
            String status = amount <= 5000 ? "SUCCESS" : "FAILED";
            return repo.save(new Payment(null, orderId, amount, status, LocalDateTime.now()));
        });
    }
}