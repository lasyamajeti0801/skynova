package com.airline.airport.repository;

import com.airline.airport.entity.Airport;
import com.airline.airport.entity.Runway;
import com.airline.airport.enums.RunwayStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Runway infrastructure.
 */
@Repository
public interface RunwayRepository extends JpaRepository<Runway, Long> {

    List<Runway> findByAirportId(Long airportId);

    List<Runway> findByAirportIdAndStatus(Long airportId, RunwayStatus status);

    Optional<Runway> findByAirportAndRunwayIdentifier(Airport airport, String identifier);

    boolean existsByAirportAndRunwayIdentifier(Airport airport, String identifier);
}
