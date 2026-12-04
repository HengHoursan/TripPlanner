package com.example.tripplanner.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request payload for creating or updating a destination province catalog entry.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DestinationProvinceRequest {

    @NotBlank(message = "Province code is required (e.g., pp, sr, kp)")
    @Size(max = 10, message = "Province code must not exceed 10 characters")
    private String code;

    @NotBlank(message = "Province name is required")
    @Size(max = 100, message = "Province name must not exceed 100 characters")
    private String name;

    private String description;

    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90.0")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90.0")
    private BigDecimal latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180.0")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180.0")
    private BigDecimal longitude;

    @Min(value = 1, message = "Default zoom level must be at least 1")
    @Max(value = 22, message = "Default zoom level must not exceed 22")
    private Integer defaultZoomLevel;
}
