package com.example.tripplanner.dto;

import com.example.tripplanner.model.ItineraryDay;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItineraryDayResponse {

    private UUID id;
    private UUID tripId;
    private int dayNumber;
    private LocalDate dayDate;
    private List<ActivityResponse> activities;

    public static ItineraryDayResponse from(ItineraryDay day) {
        if (day == null) {
            return null;
        }

        List<ActivityResponse> acts = null;
        if (day.getActivities() != null) {
            acts = day.getActivities().stream()
                    .map(ActivityResponse::from)
                    .toList();
        }

        return ItineraryDayResponse.builder()
                .id(day.getId())
                .tripId(day.getTrip() != null ? day.getTrip().getId() : null)
                .dayNumber(day.getDayNumber())
                .dayDate(day.getDayDate())
                .activities(acts)
                .build();
    }
}
