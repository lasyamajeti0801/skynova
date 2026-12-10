package com.airline.airline.repository;

import com.airline.airline.entity.Airline;
import com.airline.airline.entity.AirlineBranch;
import com.airline.airport.entity.Airport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for AirlineBranch hubs.
 */
@Repository
public interface AirlineBranchRepository extends JpaRepository<AirlineBranch, Long> {

    List<AirlineBranch> findByAirlineId(Long airlineId);

    List<AirlineBranch> findByAirportId(Long airportId);

    Optional<AirlineBranch> findByAirlineAndAirport(Airline airline, Airport airport);

    boolean existsByAirlineAndAirport(Airline airline, Airport airport);
}
