package com.airline.airport.repository;

import com.airline.airport.entity.Airport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Airport entities.
 */
@Repository
public interface AirportRepository extends JpaRepository<Airport, Long> {

    Optional<Airport> findByIataCode(String iataCode);

    Optional<Airport> findByIcaoCode(String icaoCode);

    boolean existsByIataCode(String iataCode);

    boolean existsByIcaoCode(String icaoCode);

    List<Airport> findByStatus(String status);

    @Query("SELECT a FROM Airport a WHERE " +
           "LOWER(a.iataCode) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.city) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.country) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Airport> searchAirports(@Param("query") String query, Pageable pageable);
}
