package com.airline.flight.repository;

import com.airline.flight.entity.FlightStatusEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for FlightStatusEvent transition audit trails.
 */
@Repository
public interface FlightStatusEventRepository extends JpaRepository<FlightStatusEvent, Long> {

    List<FlightStatusEvent> findByFlightIdOrderByCreatedAtDesc(Long flightId);
}
