package com.minishop.payment;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedListener {

    private final PaymentService paymentService;
    private final RabbitTemplate rabbit;

    @RabbitListener(queues = RabbitConfig.PAYMENT_QUEUE)
    public void onOrderCreated(String message) {
        String[] parts = message.split(",");
        Long orderId = Long.parseLong(parts[0]);
        double amount = Double.parseDouble(parts[1]);

        Payment payment = paymentService.process(orderId, amount);
        log.info("Payment for order {} -> {}", orderId, payment.getStatus());

        rabbit.convertAndSend(RabbitConfig.EXCHANGE, "payment.completed",
                orderId + "," + payment.getStatus());
    }
}
