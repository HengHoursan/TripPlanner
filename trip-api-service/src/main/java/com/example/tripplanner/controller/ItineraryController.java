package com.example.tripplanner.controller;

import com.example.common.dto.ApiResponse;
import com.example.tripplanner.dto.ActivityRequest;
import com.example.tripplanner.dto.ActivityResponse;
import com.example.tripplanner.dto.ItineraryDayRequest;
import com.example.tripplanner.dto.ItineraryDayResponse;
import com.example.tripplanner.service.ItineraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Itineraries & Activities", description = "Daily schedules and activity planner for trips")
@RestController
@RequestMapping("/api/v1/trips/{tripId}/itineraries")
@RequiredArgsConstructor
public class ItineraryController {

    private final ItineraryService itineraryService;

    @Operation(summary = "List itinerary days for a trip")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ItineraryDayResponse>>> getDays(@PathVariable UUID tripId) {
        return ResponseEntity.ok(ApiResponse.ok(itineraryService.getItineraryDays(tripId)));
    }

    @Operation(summary = "Add an itinerary day to a trip")
    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<ApiResponse<ItineraryDayResponse>> addDay(
            @PathVariable UUID tripId,
            @Valid @RequestBody ItineraryDayRequest request) {
        ItineraryDayResponse response = itineraryService.createItineraryDay(tripId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Itinerary day added successfully"));
    }

    @Operation(summary = "Add an activity to an itinerary day")
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{dayId}/activities")
    public ResponseEntity<ApiResponse<ActivityResponse>> addActivity(
            @PathVariable UUID tripId,
            @PathVariable UUID dayId,
            @Valid @RequestBody ActivityRequest request) {
        ActivityResponse response = itineraryService.createActivity(tripId, dayId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Activity created successfully"));
    }

    @Operation(summary = "Delete an activity from an itinerary day")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/{dayId}/activities/{activityId}")
    public ResponseEntity<ApiResponse<Void>> deleteActivity(
            @PathVariable UUID tripId,
            @PathVariable UUID dayId,
            @PathVariable UUID activityId) {
        itineraryService.deleteActivity(tripId, dayId, activityId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Activity deleted successfully"));
    }
}
