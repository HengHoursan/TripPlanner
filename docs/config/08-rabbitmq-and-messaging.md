# Tool 08: RabbitMQ Asynchronous Messaging Configuration

This guide details the concrete configuration and code for integrating **RabbitMQ** event-driven messaging into the **TripPlanner** microservices.

---

## 1. Docker Compose Configuration

Add the official RabbitMQ management container to `infrastructure/docker-compose.yml`:

```yaml
  rabbitmq:
    image: rabbitmq:3-management-alpine
    container_name: tripplanner-rabbitmq
    restart: unless-stopped
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
    ports:
      - "5672:5672"     # AMQP Messaging Port
      - "15672:15672"   # Management Web Dashboard Port
    networks:
      - tripplanner-net
```

* **Management Dashboard**: `http://localhost:15672` (Username: `guest`, Password: `guest`).

---

## 2. Maven Dependencies

Add Spring AMQP starter to `trip-service/pom.xml` (or `service-parent-starter/pom.xml`):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
```

---

## 3. Configuration (`application.yaml`)

```yaml
spring:
  rabbitmq:
    host: ${RABBITMQ_HOST:localhost}
    port: 5672
    username: ${RABBITMQ_USERNAME:guest}
    password: ${RABBITMQ_PASSWORD:guest}
    listener:
      simple:
        acknowledge-mode: auto
        retry:
          enabled: true
          initial-interval: 1000ms
          max-attempts: 3
          multiplier: 2.0
```

---

## 4. RabbitMQ Java Configuration (`RabbitMQConfig.java`)

```java
package com.example.tripplanner.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String TRIP_EXCHANGE = "trip.events.exchange";
    public static final String TRIP_CREATED_QUEUE = "trip.created.queue";
    public static final String TRIP_CREATED_ROUTING_KEY = "trip.created";

    @Bean
    public TopicExchange tripExchange() {
        return new TopicExchange(TRIP_EXCHANGE);
    }

    @Bean
    public Queue tripCreatedQueue() {
        return QueueBuilder.durable(TRIP_CREATED_QUEUE).build();
    }

    @Bean
    public Binding tripCreatedBinding(Queue tripCreatedQueue, TopicExchange tripExchange) {
        return BindingBuilder.bind(tripCreatedQueue).to(tripExchange).with("trip.*");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
```

---

## 5. Event Publishing & Consumption

### 5.1 Event Model (`TripCreatedEvent.java`)
```java
package com.example.tripplanner.dto.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripCreatedEvent implements Serializable {
    private UUID tripId;
    private String title;
    private String destination;
    private String userId;
    @Builder.Default
    private Instant createdAt = Instant.now();
}
```

### 5.2 Event Publisher (`TripEventPublisher.java`)
```java
package com.example.tripplanner.service;

import com.example.tripplanner.config.RabbitMQConfig;
import com.example.tripplanner.dto.event.TripCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishTripCreated(TripCreatedEvent event) {
        log.info("Publishing TripCreatedEvent for tripId: {}", event.getTripId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.TRIP_EXCHANGE,
                RabbitMQConfig.TRIP_CREATED_ROUTING_KEY,
                event
        );
    }
}
```

### 5.3 Event Consumer (`TripEventConsumer.java`)
```java
package com.example.tripplanner.service;

import com.example.tripplanner.config.RabbitMQConfig;
import com.example.tripplanner.dto.event.TripCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TripEventConsumer {

    @RabbitListener(queues = RabbitMQConfig.TRIP_CREATED_QUEUE)
    public void handleTripCreated(TripCreatedEvent event) {
        log.info("Received TripCreatedEvent! Processing background tasks for: {} ({})",
                event.getTitle(), event.getDestination());
        // e.g. trigger email notification, analytics calculation, etc.
    }
}
```

---

## 6. Verification
1. Start RabbitMQ via Docker:
   ```powershell
   docker compose -f infrastructure/docker-compose.yml up -d rabbitmq
   ```
2. Open the dashboard at `http://localhost:15672` (login `guest`/`guest`).
3. Verify `trip.events.exchange` and `trip.created.queue` appear under the **Exchanges** and **Queues** tabs.
4. When a trip is created via POST `/api/v1/trips`, observe the message published and consumed in the application console logs.
