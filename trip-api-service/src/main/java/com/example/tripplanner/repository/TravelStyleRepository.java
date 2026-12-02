package com.example.tripplanner.repository;

import com.example.tripplanner.model.TravelStyle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TravelStyleRepository extends JpaRepository<TravelStyle, String> {

    List<TravelStyle> findAllByOrderByRoomPerNightAsc();
}
