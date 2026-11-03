package com.airline.engineering.repository;

import com.airline.engineering.entity.AircraftRotablePart;
import com.airline.engineering.enums.PartServiceabilityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AircraftRotablePartRepository extends JpaRepository<AircraftRotablePart, Long> {

    List<AircraftRotablePart> findByCurrentInstalledAircraftId(Long aircraftId);

    List<AircraftRotablePart> findByServiceabilityStatus(PartServiceabilityStatus status);

    Optional<AircraftRotablePart> findBySerialNumber(String serialNumber);
}
