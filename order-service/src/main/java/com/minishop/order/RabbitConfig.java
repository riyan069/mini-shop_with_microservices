package com.minishop.order;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "shop.events";
    public static final String PAYMENT_QUEUE = "payment.order-created";
    public static final String PAYMENT_RESULT_QUEUE = "order.payment-completed";

    @Bean
    TopicExchange shopExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue paymentQueue() {
        return new Queue(PAYMENT_QUEUE, true);
    }

    @Bean
    Queue paymentResultQueue() {
        return new Queue(PAYMENT_RESULT_QUEUE, true);
    }

    @Bean
    Binding paymentBinding() {
        return BindingBuilder.bind(paymentQueue()).to(shopExchange()).with("order.created");
    }

    @Bean
    Binding paymentResultBinding() {
        return BindingBuilder.bind(paymentResultQueue()).to(shopExchange()).with("payment.completed");
    }
}
