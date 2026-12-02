package com.example.tripplanner.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItineraryDayRequest {

    @Min(value = 1, message = "Day number must start at 1")
    private int dayNumber;

    @NotNull(message = "Day date is required")
    private LocalDate dayDate;
}
