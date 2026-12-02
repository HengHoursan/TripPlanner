package com.example.tripplanner.dto;

import com.example.tripplanner.model.Trip;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripResponse {

    private UUID id;
    private String userId;
    private String title;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal budget;
    private Instant createdAt;
    private List<ItineraryDayResponse> itineraryDays;
    private List<ExpenseResponse> expenses;

    public static TripResponse from(Trip trip) {
        if (trip == null) {
            return null;
        }

        List<ItineraryDayResponse> days = null;
        if (trip.getItineraryDays() != null) {
            days = trip.getItineraryDays().stream()
                    .map(ItineraryDayResponse::from)
                    .toList();
        }

        List<ExpenseResponse> expList = null;
        if (trip.getExpenses() != null) {
            expList = trip.getExpenses().stream()
                    .map(ExpenseResponse::from)
                    .toList();
        }

        return TripResponse.builder()
                .id(trip.getId())
                .userId(trip.getUserId())
                .title(trip.getTitle())
                .destination(trip.getDestination())
                .startDate(trip.getStartDate())
                .endDate(trip.getEndDate())
                .budget(trip.getBudget())
                .createdAt(trip.getCreatedAt())
                .itineraryDays(days)
                .expenses(expList)
                .build();
    }
}
