package com.airline.booking.repository;

import com.airline.booking.entity.FlightSeatAllocation;
import com.airline.booking.enums.SeatAllocationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for FlightSeatAllocation with concurrency lock management.
 */
@Repository
public interface FlightSeatAllocationRepository extends JpaRepository<FlightSeatAllocation, Long> {

    List<FlightSeatAllocation> findByBookingId(Long bookingId);

    List<FlightSeatAllocation> findByFlightId(Long flightId);

    Optional<FlightSeatAllocation> findByFlightIdAndSeatId(Long flightId, Long seatId);

    // Checks if seat is currently unavailable: either CONFIRMED or currently actively LOCKED
    @Query("SELECT a FROM FlightSeatAllocation a WHERE a.flight.id = :flightId AND a.seat.id = :seatId AND " +
           "(a.allocationStatus = 'CONFIRMED' OR (a.allocationStatus = 'LOCKED' AND a.lockExpirationTime > :now))")
    Optional<FlightSeatAllocation> findActiveAllocationForSeat(
            @Param("flightId") Long flightId,
            @Param("seatId") Long seatId,
            @Param("now") Instant now);

    // Finds all active seat allocations on a flight
    @Query("SELECT a FROM FlightSeatAllocation a WHERE a.flight.id = :flightId AND " +
           "(a.allocationStatus = 'CONFIRMED' OR (a.allocationStatus = 'LOCKED' AND a.lockExpirationTime > :now))")
    List<FlightSeatAllocation> findActiveAllocationsByFlight(
            @Param("flightId") Long flightId,
            @Param("now") Instant now);

    // Releases locks that have timed out
    @Modifying
    @Query("DELETE FROM FlightSeatAllocation a WHERE a.allocationStatus = 'LOCKED' AND a.lockExpirationTime <= :now")
    int releaseExpiredLocks(@Param("now") Instant now);
}
