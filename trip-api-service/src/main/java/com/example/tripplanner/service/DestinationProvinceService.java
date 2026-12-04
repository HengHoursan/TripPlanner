package com.example.tripplanner.service;

import com.example.common.exception.ResourceNotFoundException;
import com.example.tripplanner.dto.DestinationProvinceRequest;
import com.example.tripplanner.dto.DestinationProvinceResponse;
import com.example.tripplanner.model.DestinationProvince;
import com.example.tripplanner.repository.DestinationProvinceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Service managing Cambodia destination provinces/hubs (pp, sr, kp) in the master catalog.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DestinationProvinceService {

    private static final int DEFAULT_MAP_ZOOM = 13;

    private final DestinationProvinceRepository destinationProvinceRepository;

    @Transactional(readOnly = true)
    public List<DestinationProvinceResponse> getAllProvinces() {
        return destinationProvinceRepository.findAllByOrderByNameAsc().stream()
                .map(DestinationProvinceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public DestinationProvinceResponse getProvinceByCode(String code) {
        return DestinationProvinceResponse.from(findEntityByCode(code));
    }

    @Transactional
    public DestinationProvinceResponse createProvince(DestinationProvinceRequest request) {
        String normalizedCode = normalizeCode(request.getCode());
        if (destinationProvinceRepository.existsByCode(normalizedCode)) {
            throw new IllegalArgumentException("Destination province already exists with code: " + normalizedCode);
        }

        DestinationProvince province = DestinationProvince.builder()
                .code(normalizedCode)
                .build();
        applyRequestFields(province, request);

        DestinationProvince saved = destinationProvinceRepository.save(province);
        log.info("Created destination province catalog entry: {}", saved.getCode());
        return DestinationProvinceResponse.from(saved);
    }

    @Transactional
    public DestinationProvinceResponse updateProvince(String code, DestinationProvinceRequest request) {
        DestinationProvince province = findEntityByCode(code);
        applyRequestFields(province, request);

        DestinationProvince updated = destinationProvinceRepository.save(province);
        log.info("Updated destination province catalog entry: {}", updated.getCode());
        return DestinationProvinceResponse.from(updated);
    }

    @Transactional
    public void deleteProvince(String code) {
        DestinationProvince province = findEntityByCode(code);
        destinationProvinceRepository.delete(province);
        log.info("Deleted destination province catalog entry: {}", province.getCode());
    }

    public DestinationProvince findEntityByCode(String code) {
        String normalizedCode = normalizeCode(code);
        return destinationProvinceRepository.findByCode(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Destination province not found with code: " + normalizedCode));
    }

    private void applyRequestFields(DestinationProvince province, DestinationProvinceRequest request) {
        province.setName(request.getName().trim());
        province.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        province.setLatitude(request.getLatitude());
        province.setLongitude(request.getLongitude());
        province.setDefaultZoomLevel(
                request.getDefaultZoomLevel() != null ? request.getDefaultZoomLevel() : DEFAULT_MAP_ZOOM
        );
    }

    private String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Province code must not be blank");
        }
        return code.trim().toLowerCase(Locale.ROOT);
    }
}
