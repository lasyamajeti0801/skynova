package com.airline.engineering.repository;

import com.airline.engineering.entity.AircraftTechLogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AircraftTechLogEntryRepository extends JpaRepository<AircraftTechLogEntry, Long> {

    List<AircraftTechLogEntry> findByAircraftIdOrderByCreatedAtDesc(Long aircraftId);

    List<AircraftTechLogEntry> findByIsDeferralOpenTrue();

    Optional<AircraftTechLogEntry> findByLogNumber(String logNumber);
}
