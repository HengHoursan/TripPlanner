package com.example.tripplanner.service;

import com.example.common.exception.ResourceNotFoundException;
import com.example.tripplanner.dto.TravelStyleRequest;
import com.example.tripplanner.dto.TravelStyleResponse;
import com.example.tripplanner.model.TravelStyle;
import com.example.tripplanner.repository.TravelStyleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Service managing travel style tiers (budget, mid, lux) in the master catalog.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TravelStyleService {

    private final TravelStyleRepository travelStyleRepository;

    @Transactional(readOnly = true)
    public List<TravelStyleResponse> getAllTravelStyles() {
        return travelStyleRepository.findAllByOrderByRoomPerNightAsc().stream()
                .map(TravelStyleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TravelStyleResponse getTravelStyleById(String id) {
        return TravelStyleResponse.from(findEntityById(id));
    }

    @Transactional
    public TravelStyleResponse createTravelStyle(TravelStyleRequest request) {
        String normalizedId = normalizeKey(request.getId());
        if (travelStyleRepository.existsById(normalizedId)) {
            throw new IllegalArgumentException("Travel style already exists with key: " + normalizedId);
        }

        TravelStyle style = TravelStyle.builder()
                .id(normalizedId)
                .build();
        applyRequestFields(style, request);

        TravelStyle saved = travelStyleRepository.save(style);
        log.info("Created travel style catalog entry: {}", saved.getId());
        return TravelStyleResponse.from(saved);
    }

    @Transactional
    public TravelStyleResponse updateTravelStyle(String id, TravelStyleRequest request) {
        TravelStyle style = findEntityById(id);
        applyRequestFields(style, request);

        TravelStyle updated = travelStyleRepository.save(style);
        log.info("Updated travel style catalog entry: {}", updated.getId());
        return TravelStyleResponse.from(updated);
    }

    @Transactional
    public void deleteTravelStyle(String id) {
        TravelStyle style = findEntityById(id);
        travelStyleRepository.delete(style);
        log.info("Deleted travel style catalog entry: {}", style.getId());
    }

    public TravelStyle findEntityById(String id) {
        String normalizedId = normalizeKey(id);
        return travelStyleRepository.findById(normalizedId)
                .orElseThrow(() -> new ResourceNotFoundException("Travel style not found with key: " + normalizedId));
    }

    private void applyRequestFields(TravelStyle style, TravelStyleRequest request) {
        style.setName(request.getName().trim());
        style.setRoomPerNight(request.getRoomPerNight());
        style.setFoodPerPersonPerDay(request.getFoodPerPersonPerDay());
        style.setLocalRidesPerDay(request.getLocalRidesPerDay());
        style.setDescription(request.getDescription().trim());
    }

    private String normalizeKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Travel style key must not be blank");
        }
        return key.trim().toLowerCase(Locale.ROOT);
    }
}
