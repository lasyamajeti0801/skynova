package com.airline.flight.repository;

import com.airline.flight.entity.FlightTurnaround;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for FlightTurnaround tracking.
 */
@Repository
public interface FlightTurnaroundRepository extends JpaRepository<FlightTurnaround, Long> {

    Optional<FlightTurnaround> findByFlightId(Long flightId);

    boolean existsByFlightId(Long flightId);
}
