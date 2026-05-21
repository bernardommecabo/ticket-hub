package com.bernardomecabo.ticket_hub.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RabbitExpirationConfig {
    public static final String EXPIRATION_QUEUE   = "booking.expiration.queue";
    public static final String EXPIRATION_DLX     = "booking.expiration.dlx";
    public static final String EXPIRATION_DLQ     = "booking.expiration.dlq";
    public static final long   TTL_MS             = 10000; //15 * 60 * 1000L; //15min

    @Bean
    Queue expirationQueue() {
        return new Queue(EXPIRATION_QUEUE, true, false, false, Map.of(
                "x-message-ttl", TTL_MS,
                "x-dead-letter-exchange", EXPIRATION_DLX,
                "x-dead-letter-routing-key", EXPIRATION_DLQ
        ));
    }

    @Bean
    DirectExchange expirationExchange() {
        return new DirectExchange(EXPIRATION_DLX);
    }

    @Bean
    Queue expirationDlqQueue() {
        return new Queue(EXPIRATION_DLQ, true);
    }

    @Bean
    Binding expirationBinding() {
        return BindingBuilder
                .bind(expirationDlqQueue())
                .to(expirationExchange())
                .with(EXPIRATION_DLQ);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
