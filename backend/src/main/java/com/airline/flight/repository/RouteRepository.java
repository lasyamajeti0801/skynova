package com.airline.flight.repository;

import com.airline.flight.entity.Route;
import com.airline.flight.enums.RouteStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Route entities.
 */
@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    List<Route> findByAirlineId(Long airlineId);

    List<Route> findByOriginAirportIdAndDestinationAirportId(Long originAirportId, Long destinationAirportId);

    Optional<Route> findByAirlineIdAndOriginAirportIdAndDestinationAirportId(
            Long airlineId, Long originAirportId, Long destinationAirportId);

    boolean existsByAirlineIdAndOriginAirportIdAndDestinationAirportId(
            Long airlineId, Long originAirportId, Long destinationAirportId);

    List<Route> findByStatus(RouteStatus status);

    @Query("SELECT r FROM Route r WHERE " +
           "LOWER(r.originAirport.iataCode) = LOWER(:origin) AND " +
           "LOWER(r.destinationAirport.iataCode) = LOWER(:destination) AND " +
           "r.status = 'ACTIVE'")
    List<Route> findActiveRoutesBetweenAirports(
            @Param("origin") String originIata,
            @Param("destination") String destinationIata);

    @Query("SELECT r FROM Route r WHERE " +
           "LOWER(r.originAirport.iataCode) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.destinationAirport.iataCode) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.airline.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Route> searchRoutes(@Param("query") String query, Pageable pageable);
}
