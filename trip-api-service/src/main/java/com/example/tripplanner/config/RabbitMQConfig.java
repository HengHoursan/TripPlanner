package com.example.tripplanner.config;

import com.example.common.event.TripEventConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Domain-specific RabbitMQ Declarations for Trip events.
 * Note: Jackson2JsonMessageConverter and AmqpTemplate are automatically provided
 * via Dependency Injection (DI) from common-lib-service.
 */
@Configuration
public class RabbitMQConfig {

    @Bean
    public TopicExchange tripExchange() {
        return new TopicExchange(TripEventConstants.TRIP_EXCHANGE);
    }

    @Bean
    public Queue tripCreatedQueue() {
        return QueueBuilder.durable(TripEventConstants.TRIP_CREATED_QUEUE).build();
    }

    @Bean
    public Binding tripCreatedBinding(Queue tripCreatedQueue, TopicExchange tripExchange) {
        return BindingBuilder.bind(tripCreatedQueue).to(tripExchange).with("trip.*");
    }
}
