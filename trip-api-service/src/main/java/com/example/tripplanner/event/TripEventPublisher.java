package com.example.tripplanner.event;

import com.example.common.event.TripCreatedEvent;
import com.example.common.event.TripEventConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TripEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishTripCreated(TripCreatedEvent event) {
        try {
            log.info("Publishing TripCreatedEvent for tripId: {}", event.getTripId());
            rabbitTemplate.convertAndSend(
                    TripEventConstants.TRIP_EXCHANGE,
                    TripEventConstants.TRIP_CREATED_ROUTING_KEY,
                    event
            );
        } catch (Exception e) {
            log.error("Failed to publish TripCreatedEvent for tripId: {}. Error: {}", event.getTripId(), e.getMessage());
        }
    }
}
