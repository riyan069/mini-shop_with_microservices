package com.minishop.order;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentResultListener {

    private final OrderRepository repo;

    @RabbitListener(queues = RabbitConfig.PAYMENT_RESULT_QUEUE)
    public void onPaymentCompleted(String message) {
        String[] parts = message.split(",");
        Long orderId = Long.parseLong(parts[0]);
        String paymentStatus = parts[1];

        repo.findById(orderId).ifPresent(order -> {
            order.setStatus("SUCCESS".equals(paymentStatus) ? "PAID" : "PAYMENT_FAILED");
            repo.save(order);
            log.info("Order {} -> {}", orderId, order.getStatus());
        });
    }
}
