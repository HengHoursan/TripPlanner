package com.example.tripplanner.service;

import com.example.common.event.TripCreatedEvent;
import com.example.common.exception.ResourceNotFoundException;
import com.example.common.security.SecurityUtils;
import com.example.tripplanner.dto.TripRequest;
import com.example.tripplanner.dto.TripResponse;
import com.example.tripplanner.event.TripEventPublisher;
import com.example.tripplanner.model.Trip;
import com.example.tripplanner.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final TripEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<TripResponse> getAllTrips() {
        String currentUserId = SecurityUtils.getRequiredUserId();

        // 1. Admin can inspect all trips across the platform
        if (SecurityUtils.isAdmin()) {
            log.info("Admin user {} retrieving all trips", currentUserId);
            return tripRepository.findAll().stream()
                    .map(TripResponse::from)
                    .toList();
        }

        // 2. Regular traveler only sees their own trips (Tenant Isolation)
        log.info("Traveler {} retrieving their trips", currentUserId);
        return tripRepository.findByUserIdOrderByStartDateDesc(currentUserId).stream()
                .map(TripResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TripResponse getTripById(UUID id) {
        Trip trip = findTripWithOwnershipCheck(id);
        return TripResponse.from(trip);
    }

    @Transactional
    public TripResponse createTrip(TripRequest request) {
        validateDateRange(request);
        String currentUserId = SecurityUtils.getRequiredUserId();

        Trip trip = Trip.builder()
                .userId(currentUserId)
                .title(request.getTitle())
                .destination(request.getDestination())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .budget(request.getBudget())
                .build();

        Trip savedTrip = tripRepository.save(trip);
        log.info("Trip created with ID: {} for user: {}", savedTrip.getId(), currentUserId);

        // Publish event to RabbitMQ
        eventPublisher.publishTripCreated(TripCreatedEvent.builder()
                .tripId(savedTrip.getId())
                .userId(savedTrip.getUserId())
                .title(savedTrip.getTitle())
                .destination(savedTrip.getDestination())
                .startDate(savedTrip.getStartDate())
                .endDate(savedTrip.getEndDate())
                .budget(savedTrip.getBudget())
                .build());

        return TripResponse.from(savedTrip);
    }

    @Transactional
    public TripResponse updateTrip(UUID id, TripRequest request) {
        validateDateRange(request);
        Trip trip = findTripWithOwnershipCheck(id);

        trip.setTitle(request.getTitle());
        trip.setDestination(request.getDestination());
        trip.setStartDate(request.getStartDate());
        trip.setEndDate(request.getEndDate());
        trip.setBudget(request.getBudget());

        Trip updatedTrip = tripRepository.save(trip);
        log.info("Trip {} updated by user {}", id, SecurityUtils.getRequiredUserId());
        return TripResponse.from(updatedTrip);
    }

    @Transactional
    public void deleteTrip(UUID id) {
        Trip trip = findTripWithOwnershipCheck(id);
        tripRepository.delete(trip);
        log.info("Trip {} deleted by user {}", id, SecurityUtils.getRequiredUserId());
    }

    /**
     * Resolves trip entity ensuring the caller is either the owner or an administrator.
     */
    public Trip findTripWithOwnershipCheck(UUID tripId) {
        String currentUserId = SecurityUtils.getRequiredUserId();

        if (SecurityUtils.isAdmin()) {
            return tripRepository.findById(tripId)
                    .orElseThrow(() -> new ResourceNotFoundException("Trip not found with ID: " + tripId));
        }

        return tripRepository.findByIdAndUserId(tripId, currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with ID: " + tripId));
    }

    private void validateDateRange(TripRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("Trip start date (" + request.getStartDate() 
                    + ") must not be after end date (" + request.getEndDate() + ")");
        }
    }
}
