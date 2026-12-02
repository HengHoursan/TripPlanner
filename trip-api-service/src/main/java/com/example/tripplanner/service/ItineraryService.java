package com.example.tripplanner.service;

import com.example.common.exception.ResourceNotFoundException;
import com.example.tripplanner.dto.ActivityRequest;
import com.example.tripplanner.dto.ActivityResponse;
import com.example.tripplanner.dto.ItineraryDayRequest;
import com.example.tripplanner.dto.ItineraryDayResponse;
import com.example.tripplanner.model.Activity;
import com.example.tripplanner.model.ItineraryDay;
import com.example.tripplanner.model.Trip;
import com.example.tripplanner.repository.ActivityRepository;
import com.example.tripplanner.repository.ItineraryDayRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItineraryService {

    private final TripService tripService;
    private final ItineraryDayRepository itineraryDayRepository;
    private final ActivityRepository activityRepository;

    @Transactional(readOnly = true)
    public List<ItineraryDayResponse> getItineraryDays(UUID tripId) {
        // Enforces caller ownership on the trip
        tripService.findTripWithOwnershipCheck(tripId);

        return itineraryDayRepository.findByTripIdOrderByDayNumberAsc(tripId).stream()
                .map(ItineraryDayResponse::from)
                .toList();
    }

    @Transactional
    public ItineraryDayResponse createItineraryDay(UUID tripId, ItineraryDayRequest request) {
        Trip trip = tripService.findTripWithOwnershipCheck(tripId);

        if (itineraryDayRepository.existsByTripIdAndDayNumber(tripId, request.getDayNumber())) {
            throw new IllegalArgumentException("Day number " + request.getDayNumber() + " already exists for this trip");
        }

        ItineraryDay day = ItineraryDay.builder()
                .trip(trip)
                .dayNumber(request.getDayNumber())
                .dayDate(request.getDayDate())
                .build();

        ItineraryDay saved = itineraryDayRepository.save(day);
        log.info("Created itinerary day {} for trip {}", saved.getDayNumber(), tripId);
        return ItineraryDayResponse.from(saved);
    }

    @Transactional
    public ActivityResponse createActivity(UUID tripId, UUID dayId, ActivityRequest request) {
        // Ensure trip ownership
        tripService.findTripWithOwnershipCheck(tripId);

        ItineraryDay day = itineraryDayRepository.findById(dayId)
                .orElseThrow(() -> new ResourceNotFoundException("Itinerary day not found with ID: " + dayId));

        if (!day.getTrip().getId().equals(tripId)) {
            throw new IllegalArgumentException("Itinerary day " + dayId + " does not belong to trip " + tripId);
        }

        Activity activity = Activity.builder()
                .itineraryDay(day)
                .title(request.getTitle())
                .locationName(request.getLocationName())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .cost(request.getCost())
                .notes(request.getNotes())
                .build();

        Activity saved = activityRepository.save(activity);
        log.info("Created activity {} under itinerary day {}", saved.getTitle(), dayId);
        return ActivityResponse.from(saved);
    }

    @Transactional
    public void deleteActivity(UUID tripId, UUID dayId, UUID activityId) {
        tripService.findTripWithOwnershipCheck(tripId);

        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found with ID: " + activityId));

        if (!activity.getItineraryDay().getId().equals(dayId)) {
            throw new IllegalArgumentException("Activity does not belong to itinerary day " + dayId);
        }

        activityRepository.delete(activity);
        log.info("Deleted activity {} from itinerary day {}", activityId, dayId);
    }
}
