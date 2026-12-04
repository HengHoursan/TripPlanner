package com.example.tripplanner.service;

import com.example.common.exception.ResourceNotFoundException;
import com.example.tripplanner.dto.TravelStyleRequest;
import com.example.tripplanner.dto.TravelStyleResponse;
import com.example.tripplanner.model.TravelStyle;
import com.example.tripplanner.repository.TravelStyleRepository;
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
class TravelStyleServiceTest {

    @Mock
    private TravelStyleRepository travelStyleRepository;

    @InjectMocks
    private TravelStyleService travelStyleService;

    @Test
    void getAllTravelStylesReturnsMappedOrderedList() {
        TravelStyle budget = TravelStyle.builder()
                .id(UUID.randomUUID())
                .code("budget")
                .name("Budget")
                .roomPerNight(new BigDecimal("14.00"))
                .foodPerPersonPerDay(new BigDecimal("9.00"))
                .localRidesPerDay(new BigDecimal("6.00"))
                .description("Guesthouse, street food, shared tuk-tuks")
                .build();
        TravelStyle mid = TravelStyle.builder()
                .id(UUID.randomUUID())
                .code("mid")
                .name("Comfort")
                .roomPerNight(new BigDecimal("38.00"))
                .foodPerPersonPerDay(new BigDecimal("20.00"))
                .localRidesPerDay(new BigDecimal("12.00"))
                .description("3-star hotel, local restaurants, private tuk-tuk")
                .build();

        when(travelStyleRepository.findAllByOrderByRoomPerNightAsc()).thenReturn(List.of(budget, mid));

        List<TravelStyleResponse> result = travelStyleService.getAllTravelStyles();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getCode()).isEqualTo("budget");
        assertThat(result.get(1).getCode()).isEqualTo("mid");
        assertThat(result.get(1).getRoomPerNight()).isEqualByComparingTo("38.00");
    }

    @Test
    void getTravelStyleByCodeNormalizesKeyAndReturnsStyle() {
        TravelStyle mid = TravelStyle.builder()
                .id(UUID.randomUUID())
                .code("mid")
                .name("Comfort")
                .roomPerNight(new BigDecimal("38.00"))
                .foodPerPersonPerDay(new BigDecimal("20.00"))
                .localRidesPerDay(new BigDecimal("12.00"))
                .description("3-star hotel, local restaurants, private tuk-tuk")
                .build();
        when(travelStyleRepository.findByCode("mid")).thenReturn(Optional.of(mid));

        TravelStyleResponse response = travelStyleService.getTravelStyleByCode("  MID ");

        assertThat(response.getCode()).isEqualTo("mid");
        assertThat(response.getName()).isEqualTo("Comfort");
    }

    @Test
    void getTravelStyleByCodeThrowsNotFoundWhenMissing() {
        when(travelStyleRepository.findByCode("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> travelStyleService.getTravelStyleByCode("unknown"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("unknown");
    }

    @Test
    void createTravelStyleNormalizesCodeAndSaves() {
        TravelStyleRequest request = TravelStyleRequest.builder()
                .code(" LUX ")
                .name(" Premium ")
                .roomPerNight(new BigDecimal("95.00"))
                .foodPerPersonPerDay(new BigDecimal("42.00"))
                .localRidesPerDay(new BigDecimal("30.00"))
                .description(" 4-5 star hotel, nice dining, private car ")
                .build();

        when(travelStyleRepository.existsByCode("lux")).thenReturn(false);
        when(travelStyleRepository.save(any(TravelStyle.class))).thenAnswer(inv -> inv.getArgument(0));

        TravelStyleResponse response = travelStyleService.createTravelStyle(request);

        assertThat(response.getCode()).isEqualTo("lux");
        assertThat(response.getName()).isEqualTo("Premium");
        assertThat(response.getDescription()).isEqualTo("4-5 star hotel, nice dining, private car");
        verify(travelStyleRepository).save(any(TravelStyle.class));
    }

    @Test
    void createTravelStyleRejectsDuplicateCode() {
        TravelStyleRequest request = TravelStyleRequest.builder()
                .code("budget")
                .name("Budget")
                .roomPerNight(new BigDecimal("14.00"))
                .foodPerPersonPerDay(new BigDecimal("9.00"))
                .localRidesPerDay(new BigDecimal("6.00"))
                .description("Duplicate")
                .build();

        when(travelStyleRepository.existsByCode("budget")).thenReturn(true);

        assertThatThrownBy(() -> travelStyleService.createTravelStyle(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("budget");
    }

    @Test
    void updateTravelStyleUpdatesFieldsAndSaves() {
        TravelStyle existing = TravelStyle.builder()
                .id(UUID.randomUUID())
                .code("mid")
                .name("Comfort")
                .roomPerNight(new BigDecimal("38.00"))
                .foodPerPersonPerDay(new BigDecimal("20.00"))
                .localRidesPerDay(new BigDecimal("12.00"))
                .description("Old description")
                .build();
        TravelStyleRequest update = TravelStyleRequest.builder()
                .code("mid")
                .name("Comfort Plus")
                .roomPerNight(new BigDecimal("45.00"))
                .foodPerPersonPerDay(new BigDecimal("24.00"))
                .localRidesPerDay(new BigDecimal("15.00"))
                .description("Updated description")
                .build();

        when(travelStyleRepository.findByCode("mid")).thenReturn(Optional.of(existing));
        when(travelStyleRepository.save(any(TravelStyle.class))).thenAnswer(inv -> inv.getArgument(0));

        TravelStyleResponse response = travelStyleService.updateTravelStyle("mid", update);

        assertThat(response.getName()).isEqualTo("Comfort Plus");
        assertThat(response.getRoomPerNight()).isEqualByComparingTo("45.00");
        assertThat(response.getDescription()).isEqualTo("Updated description");
    }

    @Test
    void deleteTravelStyleDeletesExistingRecord() {
        TravelStyle existing = TravelStyle.builder().id(UUID.randomUUID()).code("budget").build();
        when(travelStyleRepository.findByCode("budget")).thenReturn(Optional.of(existing));

        travelStyleService.deleteTravelStyle("budget");

        verify(travelStyleRepository).delete(existing);
    }
}
