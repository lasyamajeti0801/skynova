package com.airline.aircraft.repository;

import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.CabinClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for physical aircraft Seat layout maps.
 */
@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByAircraftId(Long aircraftId);

    List<Seat> findByAircraftIdAndActiveTrue(Long aircraftId);

    List<Seat> findByAircraftIdAndCabinClass(Long aircraftId, CabinClass cabinClass);

    Optional<Seat> findByAircraftIdAndSeatNumber(Long aircraftId, String seatNumber);

    boolean existsByAircraftIdAndSeatNumber(Long aircraftId, String seatNumber);

    long countByAircraftIdAndActiveTrue(Long aircraftId);
}
