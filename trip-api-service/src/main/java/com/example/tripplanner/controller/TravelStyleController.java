package com.example.tripplanner.controller;

import com.example.common.dto.ApiResponse;
import com.example.tripplanner.dto.TravelStyleRequest;
import com.example.tripplanner.dto.TravelStyleResponse;
import com.example.tripplanner.service.TravelStyleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Travel Styles Catalog", description = "Publicly readable travel tiers (budget, mid, lux) with admin management")
@RestController
@RequestMapping("/api/v1/catalog/travel-styles")
@RequiredArgsConstructor
public class TravelStyleController {

    private final TravelStyleService travelStyleService;

    @Operation(summary = "List travel styles", description = "Returns all travel style tiers ordered from lowest to highest room rate.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<TravelStyleResponse>>> getAllTravelStyles() {
        return ResponseEntity.ok(ApiResponse.ok(travelStyleService.getAllTravelStyles()));
    }

    @Operation(summary = "Get travel style by key", description = "Fetches a travel style tier by key (e.g., budget, mid, lux).")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TravelStyleResponse>> getTravelStyleById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(travelStyleService.getTravelStyleById(id)));
    }

    @Operation(summary = "Create a travel style", description = "Admin-only endpoint to register a new travel style tier.")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<TravelStyleResponse>> createTravelStyle(
            @Valid @RequestBody TravelStyleRequest request) {
        TravelStyleResponse response = travelStyleService.createTravelStyle(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Travel style created successfully"));
    }

    @Operation(summary = "Update a travel style", description = "Admin-only endpoint to update rates or description for a travel style tier.")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TravelStyleResponse>> updateTravelStyle(
            @PathVariable String id,
            @Valid @RequestBody TravelStyleRequest request) {
        TravelStyleResponse response = travelStyleService.updateTravelStyle(id, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Travel style updated successfully"));
    }

    @Operation(summary = "Delete a travel style", description = "Admin-only endpoint to delete a travel style tier.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTravelStyle(@PathVariable String id) {
        travelStyleService.deleteTravelStyle(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Travel style deleted successfully"));
    }
}
