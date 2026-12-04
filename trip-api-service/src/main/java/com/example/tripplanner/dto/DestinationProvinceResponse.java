package com.example.tripplanner.dto;

import com.example.tripplanner.model.DestinationProvince;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * API response representation of a destination province with map coordinates.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DestinationProvinceResponse {

    private UUID id;
    private String code;
    private String name;
    private String description;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer defaultZoomLevel;

    public static DestinationProvinceResponse from(DestinationProvince province) {
        if (province == null) {
            return null;
        }
        return DestinationProvinceResponse.builder()
                .id(province.getId())
                .code(province.getCode())
                .name(province.getName())
                .description(province.getDescription())
                .latitude(province.getLatitude())
                .longitude(province.getLongitude())
                .defaultZoomLevel(province.getDefaultZoomLevel())
                .build();
    }
}
