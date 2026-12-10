package com.airline.sustainability.repository;

import com.airline.sustainability.entity.FlightEmissionsCorsiaRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FlightEmissionsCorsiaRecordRepository extends JpaRepository<FlightEmissionsCorsiaRecord, Long> {

    Optional<FlightEmissionsCorsiaRecord> findByFlightId(Long flightId);
}
