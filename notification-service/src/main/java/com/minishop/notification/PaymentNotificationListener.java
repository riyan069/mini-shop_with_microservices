package com.minishop.notification;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PaymentNotificationListener {

    private final List<String> sent = new CopyOnWriteArrayList<>();

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onPaymentCompleted(String message) {
        String[] parts = message.split(",");
        String orderId = parts[0];
        String status = parts[1];

        String text = "SUCCESS".equals(status)
                ? "Order #" + orderId + ": payment received. Thank you!"
                : "Order #" + orderId + ": payment failed. Please try again.";

        log.info("Sending notification -> {}", text);
        sent.add(text);
    }

    public List<String> getSent() {
        return sent;
    }
}
