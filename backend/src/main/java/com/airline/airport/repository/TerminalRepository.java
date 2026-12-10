package com.airline.airport.repository;

import com.airline.airport.entity.Airport;
import com.airline.airport.entity.Terminal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Terminal entities.
 */
@Repository
public interface TerminalRepository extends JpaRepository<Terminal, Long> {

    List<Terminal> findByAirportId(Long airportId);

    Optional<Terminal> findByAirportAndName(Airport airport, String name);

    boolean existsByAirportAndName(Airport airport, String name);
}
