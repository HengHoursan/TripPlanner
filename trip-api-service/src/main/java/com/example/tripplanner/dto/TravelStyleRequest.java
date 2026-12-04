package com.example.tripplanner.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request payload for creating or updating a travel style catalog entry.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TravelStyleRequest {

    @NotBlank(message = "Travel style key (code) is required")
    @Size(max = 20, message = "Travel style key must not exceed 20 characters")
    private String code;

    @NotBlank(message = "Travel style name is required")
    @Size(max = 50, message = "Travel style name must not exceed 50 characters")
    private String name;

    @NotNull(message = "Room rate per night is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Room rate must be zero or positive")
    private BigDecimal roomPerNight;

    @NotNull(message = "Food rate per person per day is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Food rate must be zero or positive")
    private BigDecimal foodPerPersonPerDay;

    @NotNull(message = "Local rides rate per day is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Local rides rate must be zero or positive")
    private BigDecimal localRidesPerDay;

    @NotBlank(message = "Description is required")
    private String description;
}
