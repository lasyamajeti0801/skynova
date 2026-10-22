package com.airline.ramp.repository;

import com.airline.ramp.entity.AircraftTurnaroundSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AircraftTurnaroundScheduleRepository extends JpaRepository<AircraftTurnaroundSchedule, Long> {

    Optional<AircraftTurnaroundSchedule> findByFlightId(Long flightId);
}
