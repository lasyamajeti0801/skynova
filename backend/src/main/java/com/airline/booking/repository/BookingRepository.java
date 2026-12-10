package com.airline.booking.repository;

import com.airline.booking.entity.Booking;
import com.airline.booking.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Booking entities.
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByPnr(String pnr);

    Optional<Booking> findByBookingReference(String bookingReference);

    boolean existsByPnr(String pnr);

    Page<Booking> findByUserId(Long userId, Pageable pageable);

    Page<Booking> findByBookingStatus(BookingStatus status, Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE " +
           "LOWER(b.pnr) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(b.contactEmail) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Booking> searchBookings(@Param("query") String query, Pageable pageable);

    @Query("SELECT bf.booking FROM BookingFlight bf WHERE bf.flight.id = :flightId")
    List<Booking> findByFlightId(@Param("flightId") Long flightId);
}
