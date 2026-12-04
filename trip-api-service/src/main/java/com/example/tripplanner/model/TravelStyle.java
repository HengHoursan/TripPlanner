package com.example.tripplanner.model;

import com.example.common.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

/**
 * Master catalog travel tier defining daily baseline rates for rooms, food, and local rides.
 */
@Entity
@Table(name = "travel_styles")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TravelStyle extends BaseEntity {

    @Column(nullable = false, unique = true, length = 20)
    private String code;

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
