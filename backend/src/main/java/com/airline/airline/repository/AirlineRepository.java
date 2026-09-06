package com.airline.airline.repository;

import com.airline.airline.entity.Airline;
import com.airline.airline.enums.AirlineStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Airline entities.
 */
@Repository
public interface AirlineRepository extends JpaRepository<Airline, Long> {

    Optional<Airline> findByIataCode(String iataCode);

    Optional<Airline> findByIcaoCode(String icaoCode);

    boolean existsByIataCode(String iataCode);

    boolean existsByIcaoCode(String icaoCode);

    List<Airline> findByStatus(AirlineStatus status);

    @Query("SELECT a FROM Airline a WHERE " +
           "LOWER(a.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.iataCode) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.country) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Airline> searchAirlines(@Param("query") String query, Pageable pageable);
}
