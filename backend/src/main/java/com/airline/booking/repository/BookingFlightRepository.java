package com.airline.booking.repository;

import com.airline.booking.entity.BookingFlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for BookingFlight segment associations.
 */
@Repository
public interface BookingFlightRepository extends JpaRepository<BookingFlight, Long> {

    List<BookingFlight> findByBookingId(Long bookingId);

    List<BookingFlight> findByFlightId(Long flightId);
}
