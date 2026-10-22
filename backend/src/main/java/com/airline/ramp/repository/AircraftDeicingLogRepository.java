package com.airline.ramp.repository;

import com.airline.ramp.entity.AircraftDeicingLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AircraftDeicingLogRepository extends JpaRepository<AircraftDeicingLog, Long> {

    List<AircraftDeicingLog> findByFlightId(Long flightId);
}
