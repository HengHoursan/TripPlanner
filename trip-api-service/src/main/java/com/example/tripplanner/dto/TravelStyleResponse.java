package com.example.tripplanner.dto;

import com.example.tripplanner.model.TravelStyle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * API response representation of a travel style catalog entry.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TravelStyleResponse {

    private UUID id;
    private String code;
    private String name;
    private BigDecimal roomPerNight;
    private BigDecimal foodPerPersonPerDay;
    private BigDecimal localRidesPerDay;
    private String description;

    public static TravelStyleResponse from(TravelStyle style) {
        if (style == null) {
            return null;
        }
        return TravelStyleResponse.builder()
                .id(style.getId())
                .code(style.getCode())
                .name(style.getName())
                .roomPerNight(style.getRoomPerNight())
                .foodPerPersonPerDay(style.getFoodPerPersonPerDay())
                .localRidesPerDay(style.getLocalRidesPerDay())
                .description(style.getDescription())
                .build();
    }
}
