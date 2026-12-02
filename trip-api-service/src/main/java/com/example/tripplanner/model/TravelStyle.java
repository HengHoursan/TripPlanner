package com.example.tripplanner.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Master catalog travel tier defining daily baseline rates for rooms, food, and local rides.
 */
@Entity
@Table(name = "travel_styles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TravelStyle {

    @Id
    @Column(length = 20)
    private String id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(name = "room_per_night", nullable = false, precision = 10, scale = 2)
    private BigDecimal roomPerNight;

    @Column(name = "food_per_person_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal foodPerPersonPerDay;

    @Column(name = "local_rides_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal localRidesPerDay;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
}
