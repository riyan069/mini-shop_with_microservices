package com.minishop.payment;

public record PaymentRequest(Long orderId, double amount) {
}