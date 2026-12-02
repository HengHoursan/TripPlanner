package com.example.tripplanner.dto;

import com.example.tripplanner.model.Activity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityResponse {

    private UUID id;
    private UUID itineraryDayId;
    private String title;
    private String locationName;
    private LocalTime startTime;
    private LocalTime endTime;
    private BigDecimal cost;
    private String notes;

    public static ActivityResponse from(Activity activity) {
        if (activity == null) {
            return null;
        }

        return ActivityResponse.builder()
                .id(activity.getId())
                .itineraryDayId(activity.getItineraryDay() != null ? activity.getItineraryDay().getId() : null)
                .title(activity.getTitle())
                .locationName(activity.getLocationName())
                .startTime(activity.getStartTime())
                .endTime(activity.getEndTime())
                .cost(activity.getCost())
                .notes(activity.getNotes())
                .build();
    }
}
