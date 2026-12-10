package com.airline.ancillary.repository;

import com.airline.ancillary.entity.BookingAncillaryOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingAncillaryOrderRepository extends JpaRepository<BookingAncillaryOrder, Long> {

    List<BookingAncillaryOrder> findByBookingId(Long bookingId);

    List<BookingAncillaryOrder> findByFlightId(Long flightId);
}
