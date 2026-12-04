package com.example.tripplanner.repository;

import com.example.tripplanner.model.TravelStyle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TravelStyleRepository extends JpaRepository<TravelStyle, UUID> {

    List<TravelStyle> findAllByOrderByRoomPerNightAsc();

    Optional<TravelStyle> findByCode(String code);

    boolean existsByCode(String code);
}
