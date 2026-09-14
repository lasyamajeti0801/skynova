package com.airline.flight.repository;

import com.airline.flight.entity.Flight;
import com.airline.flight.enums.FlightStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Flight operations with overlap conflict checking.
 */
@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    Optional<Flight> findByFlightNumberAndScheduledDepartureTime(String flightNumber, Instant departureTime);

    boolean existsByFlightNumberAndScheduledDepartureTime(String flightNumber, Instant departureTime);

    Page<Flight> findByStatus(FlightStatus status, Pageable pageable);

    List<Flight> findByAirlineId(Long airlineId);

    // 1. Aircraft Conflict Detection Query:
    // Finds any active (non-cancelled) flights for the given aircraft where the time ranges overlap
    @Query("SELECT f FROM Flight f WHERE f.aircraft.id = :aircraftId " +
           "AND f.status <> 'CANCELLED' " +
           "AND (:excludeFlightId IS NULL OR f.id <> :excludeFlightId) " +
           "AND NOT (f.scheduledArrivalTime <= :startWindow OR f.scheduledDepartureTime >= :endWindow)")
    List<Flight> findConflictingFlightsForAircraft(
            @Param("aircraftId") Long aircraftId,
            @Param("startWindow") Instant startWindow,
            @Param("endWindow") Instant endWindow,
            @Param("excludeFlightId") Long excludeFlightId);

    // 2. Gate Conflict Detection Query:
    // Checks if the departure gate is occupied by another departing flight within a 45-minute window
    @Query("SELECT f FROM Flight f WHERE " +
           "(f.departureGate.id = :gateId OR f.arrivalGate.id = :gateId) " +
           "AND f.status <> 'CANCELLED' " +
           "AND (:excludeFlightId IS NULL OR f.id <> :excludeFlightId) " +
           "AND NOT (f.scheduledArrivalTime <= :startWindow OR f.scheduledDepartureTime >= :endWindow)")
    List<Flight> findConflictingFlightsForGate(
            @Param("gateId") Long gateId,
            @Param("startWindow") Instant startWindow,
            @Param("endWindow") Instant endWindow,
            @Param("excludeFlightId") Long excludeFlightId);

    // 3. Flight Search by Origin, Destination, and Departure Date Range
    @Query("SELECT f FROM Flight f WHERE " +
           "LOWER(f.route.originAirport.iataCode) = LOWER(:origin) AND " +
           "LOWER(f.route.destinationAirport.iataCode) = LOWER(:destination) AND " +
           "f.scheduledDepartureTime >= :startDate AND " +
           "f.scheduledDepartureTime <= :endDate AND " +
           "f.status IN ('SCHEDULED', 'BOARDING', 'DELAYED') " +
           "ORDER BY f.scheduledDepartureTime ASC")
    List<Flight> searchFlights(
            @Param("origin") String originIata,
            @Param("destination") String destinationIata,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    // 4. Live Dispatch Query: flights departing or arriving at an airport within the next 24 hours
    @Query("SELECT f FROM Flight f WHERE " +
           "(f.route.originAirport.id = :airportId OR f.route.destinationAirport.id = :airportId) AND " +
           "f.scheduledDepartureTime >= :nowMinus2Hours AND " +
           "f.scheduledDepartureTime <= :nowPlus24Hours " +
           "ORDER BY f.scheduledDepartureTime ASC")
    List<Flight> findAirportRadarFlights(
            @Param("airportId") Long airportId,
            @Param("nowMinus2Hours") Instant nowMinus2Hours,
            @Param("nowPlus24Hours") Instant nowPlus24Hours);
}
