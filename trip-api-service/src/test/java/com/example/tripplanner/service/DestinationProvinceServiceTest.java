package com.example.tripplanner.service;

import com.example.common.exception.ResourceNotFoundException;
import com.example.tripplanner.dto.DestinationProvinceRequest;
import com.example.tripplanner.dto.DestinationProvinceResponse;
import com.example.tripplanner.model.DestinationProvince;
import com.example.tripplanner.repository.DestinationProvinceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DestinationProvinceServiceTest {

    @Mock
    private DestinationProvinceRepository destinationProvinceRepository;

    @InjectMocks
    private DestinationProvinceService destinationProvinceService;

    @Test
    void getAllProvincesReturnsMappedOrderedList() {
        DestinationProvince kp = DestinationProvince.builder()
                .id(UUID.randomUUID())
                .code("kp")
                .name("Kampot")
                .latitude(new BigDecimal("10.6104000"))
                .longitude(new BigDecimal("104.1815000"))
                .defaultZoomLevel(14)
                .build();
        DestinationProvince pp = DestinationProvince.builder()
                .id(UUID.randomUUID())
                .code("pp")
                .name("Phnom Penh")
                .latitude(new BigDecimal("11.5564000"))
                .longitude(new BigDecimal("104.9282000"))
                .defaultZoomLevel(13)
                .build();

        when(destinationProvinceRepository.findAllByOrderByNameAsc()).thenReturn(List.of(kp, pp));

        List<DestinationProvinceResponse> result = destinationProvinceService.getAllProvinces();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getCode()).isEqualTo("kp");
        assertThat(result.get(0).getDefaultZoomLevel()).isEqualTo(14);
        assertThat(result.get(1).getCode()).isEqualTo("pp");
    }

    @Test
    void getProvinceByCodeNormalizesKeyAndReturnsProvince() {
        DestinationProvince sr = DestinationProvince.builder()
                .id(UUID.randomUUID())
                .code("sr")
                .name("Siem Reap")
                .latitude(new BigDecimal("13.3671000"))
                .longitude(new BigDecimal("103.8448000"))
                .defaultZoomLevel(13)
                .build();
        when(destinationProvinceRepository.findByCode("sr")).thenReturn(Optional.of(sr));

        DestinationProvinceResponse response = destinationProvinceService.getProvinceByCode("  SR ");

        assertThat(response.getCode()).isEqualTo("sr");
        assertThat(response.getName()).isEqualTo("Siem Reap");
        assertThat(response.getLatitude()).isEqualByComparingTo("13.3671000");
    }

    @Test
    void getProvinceByCodeThrowsNotFoundWhenMissing() {
        when(destinationProvinceRepository.findByCode("btb")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> destinationProvinceService.getProvinceByCode("btb"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("btb");
    }

    @Test
    void createProvinceNormalizesCodeAndAppliesDefaultZoomWhenNull() {
        DestinationProvinceRequest request = DestinationProvinceRequest.builder()
                .code(" KEP ")
                .name(" Kep ")
                .description(" Coastal crab market province ")
                .latitude(new BigDecimal("10.4829000"))
                .longitude(new BigDecimal("104.3167000"))
                .defaultZoomLevel(null)
                .build();

        when(destinationProvinceRepository.existsByCode("kep")).thenReturn(false);
        when(destinationProvinceRepository.save(any(DestinationProvince.class))).thenAnswer(inv -> inv.getArgument(0));

        DestinationProvinceResponse response = destinationProvinceService.createProvince(request);

        assertThat(response.getCode()).isEqualTo("kep");
        assertThat(response.getName()).isEqualTo("Kep");
        assertThat(response.getDescription()).isEqualTo("Coastal crab market province");
        assertThat(response.getDefaultZoomLevel()).isEqualTo(13);
        verify(destinationProvinceRepository).save(any(DestinationProvince.class));
    }

    @Test
    void createProvinceRejectsDuplicateCode() {
        DestinationProvinceRequest request = DestinationProvinceRequest.builder()
                .code("pp")
                .name("Phnom Penh")
                .build();

        when(destinationProvinceRepository.existsByCode("pp")).thenReturn(true);

        assertThatThrownBy(() -> destinationProvinceService.createProvince(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pp");
    }

    @Test
    void updateProvinceUpdatesFieldsAndSaves() {
        DestinationProvince existing = DestinationProvince.builder()
                .id(UUID.randomUUID())
                .code("kp")
                .name("Kampot")
                .description("Old description")
                .defaultZoomLevel(13)
                .build();
        DestinationProvinceRequest update = DestinationProvinceRequest.builder()
                .code("kp")
                .name("Kampot Province")
                .description("Updated description")
                .latitude(new BigDecimal("10.6104000"))
                .longitude(new BigDecimal("104.1815000"))
                .defaultZoomLevel(14)
                .build();

        when(destinationProvinceRepository.findByCode("kp")).thenReturn(Optional.of(existing));
        when(destinationProvinceRepository.save(any(DestinationProvince.class))).thenAnswer(inv -> inv.getArgument(0));

        DestinationProvinceResponse response = destinationProvinceService.updateProvince("kp", update);

        assertThat(response.getName()).isEqualTo("Kampot Province");
        assertThat(response.getDescription()).isEqualTo("Updated description");
        assertThat(response.getDefaultZoomLevel()).isEqualTo(14);
    }

    @Test
    void deleteProvinceDeletesExistingRecord() {
        DestinationProvince existing = DestinationProvince.builder().id(UUID.randomUUID()).code("kp").build();
        when(destinationProvinceRepository.findByCode("kp")).thenReturn(Optional.of(existing));

        destinationProvinceService.deleteProvince("kp");

        verify(destinationProvinceRepository).delete(existing);
    }
}
