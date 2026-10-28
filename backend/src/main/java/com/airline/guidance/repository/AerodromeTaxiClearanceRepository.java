package com.airline.guidance.repository;

import com.airline.guidance.entity.AerodromeTaxiClearance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AerodromeTaxiClearanceRepository extends JpaRepository<AerodromeTaxiClearance, Long> {

    Optional<AerodromeTaxiClearance> findByClearanceCode(String clearanceCode);

    List<AerodromeTaxiClearance> findByFlightId(Long flightId);
}
