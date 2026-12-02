package com.example.tripplanner.repository;

import com.example.tripplanner.model.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TripRepository extends JpaRepository<Trip, UUID> {

    List<Trip> findByUserIdOrderByStartDateDesc(String userId);

    Page<Trip> findByUserId(String userId, Pageable pageable);

    Optional<Trip> findByIdAndUserId(UUID id, String userId);

    boolean existsByIdAndUserId(UUID id, String userId);

    void deleteByIdAndUserId(UUID id, String userId);
}
