package com.minishop.payment;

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

    @Bean
    TopicExchange shopExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue paymentQueue() {
        return new Queue(PAYMENT_QUEUE, true);
    }

    @Bean
    Binding paymentBinding(Queue paymentQueue, TopicExchange shopExchange) {
        return BindingBuilder.bind(paymentQueue).to(shopExchange).with("order.created");
    }
}
