package com.airline.atc.repository;

import com.airline.atc.entity.ApronMovementClearance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApronMovementClearanceRepository extends JpaRepository<ApronMovementClearance, Long> {

    List<ApronMovementClearance> findByFlightIdOrderByIssuedAtDesc(Long flightId);
}
