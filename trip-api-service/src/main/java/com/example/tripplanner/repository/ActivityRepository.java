package com.example.tripplanner.repository;

import com.example.tripplanner.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, UUID> {

    List<Activity> findByItineraryDayIdOrderByStartTimeAsc(UUID itineraryDayId);
}
