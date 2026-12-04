package com.example.tripplanner.controller;

import com.example.common.dto.ApiResponse;
import com.example.tripplanner.dto.DestinationProvinceRequest;
import com.example.tripplanner.dto.DestinationProvinceResponse;
import com.example.tripplanner.service.DestinationProvinceService;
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

@Tag(name = "Destination Provinces Catalog", description = "Publicly readable Cambodia provinces/hubs (pp, sr, kp) with GPS coordinates and admin management")
@RestController
@RequestMapping("/api/v1/catalog/provinces")
@RequiredArgsConstructor
public class DestinationProvinceController {

    private final DestinationProvinceService destinationProvinceService;

    @Operation(summary = "List destination provinces", description = "Returns all destination provinces ordered alphabetically by name.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<DestinationProvinceResponse>>> getAllProvinces() {
        return ResponseEntity.ok(ApiResponse.ok(destinationProvinceService.getAllProvinces()));
    }

    @Operation(summary = "Get destination province by code", description = "Fetches a destination province by code (e.g., pp, sr, kp).")
    @GetMapping("/{code}")
    public ResponseEntity<ApiResponse<DestinationProvinceResponse>> getProvinceByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok(destinationProvinceService.getProvinceByCode(code)));
    }

    @Operation(summary = "Create a destination province", description = "Admin-only endpoint to register a new destination province.")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<DestinationProvinceResponse>> createProvince(
            @Valid @RequestBody DestinationProvinceRequest request) {
        DestinationProvinceResponse response = destinationProvinceService.createProvince(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Destination province created successfully"));
    }

    @Operation(summary = "Update a destination province", description = "Admin-only endpoint to update name, description, or map coordinates for a destination province.")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{code}")
    public ResponseEntity<ApiResponse<DestinationProvinceResponse>> updateProvince(
            @PathVariable String code,
            @Valid @RequestBody DestinationProvinceRequest request) {
        DestinationProvinceResponse response = destinationProvinceService.updateProvince(code, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Destination province updated successfully"));
    }

    @Operation(summary = "Delete a destination province", description = "Admin-only endpoint to delete a destination province.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{code}")
    public ResponseEntity<ApiResponse<Void>> deleteProvince(@PathVariable String code) {
        destinationProvinceService.deleteProvince(code);
        return ResponseEntity.ok(ApiResponse.ok(null, "Destination province deleted successfully"));
    }
}
