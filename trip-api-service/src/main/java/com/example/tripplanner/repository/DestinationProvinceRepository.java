package com.example.tripplanner.repository;

import com.example.tripplanner.model.DestinationProvince;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DestinationProvinceRepository extends JpaRepository<DestinationProvince, UUID> {

    List<DestinationProvince> findAllByOrderByNameAsc();

    Optional<DestinationProvince> findByCode(String code);

    boolean existsByCode(String code);
}
