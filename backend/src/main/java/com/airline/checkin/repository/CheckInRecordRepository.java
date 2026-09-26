package com.airline.checkin.repository;

import com.airline.checkin.entity.CheckInRecord;
import com.airline.checkin.enums.CheckInStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CheckInRecordRepository extends JpaRepository<CheckInRecord, Long> {

    Optional<CheckInRecord> findByFlightIdAndPassengerId(Long flightId, Long passengerId);

    boolean existsByFlightIdAndPassengerId(Long flightId, Long passengerId);

    Optional<CheckInRecord> findByBarcodePayload(String barcodePayload);

    List<CheckInRecord> findByFlightId(Long flightId);

    List<CheckInRecord> findByBookingId(Long bookingId);

    long countByFlightIdAndCheckInStatus(Long flightId, CheckInStatus status);

    @Query("SELECT COALESCE(MAX(c.sequenceNumber), 0) FROM CheckInRecord c WHERE c.flight.id = :flightId")
    int findMaxSequenceNumberByFlightId(@Param("flightId") Long flightId);
}
