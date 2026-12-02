package com.example.tripplanner.repository;

import com.example.tripplanner.model.ItineraryDay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItineraryDayRepository extends JpaRepository<ItineraryDay, UUID> {

    List<ItineraryDay> findByTripIdOrderByDayNumberAsc(UUID tripId);

    Optional<ItineraryDay> findByTripIdAndDayNumber(UUID tripId, int dayNumber);

    boolean existsByTripIdAndDayNumber(UUID tripId, int dayNumber);
}
