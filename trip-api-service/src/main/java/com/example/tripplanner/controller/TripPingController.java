package com.example.tripplanner.controller;

import com.example.common.dto.ApiResponse;
import com.example.common.dto.UserSummaryDTO;
import com.example.common.security.SecurityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Foundation Connectivity & Health Ping Controller.
 * Verifies Gateway routing, Eureka service discovery, and Keycloak JWT validation.
 */
@RestController
@RequestMapping("/api/v1/trips")
public class TripPingController {

    @GetMapping("/ping")
    public ResponseEntity<ApiResponse<Map<String, Object>>> ping() {
        UserSummaryDTO user = SecurityUtils.getCurrentUser().orElse(null);
        Map<String, Object> data = Map.of(
                "service", "trip-api-service",
                "status", "UP",
                "authenticatedUser", user != null ? user : "Anonymous"
        );
        return ResponseEntity.ok(ApiResponse.success(data, "trip-api-service is healthy"));
    }
}
