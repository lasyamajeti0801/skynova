package com.airline.atc.repository;

import com.airline.atc.entity.AirportSlotAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AirportSlotAllocationRepository extends JpaRepository<AirportSlotAllocation, Long> {

    List<AirportSlotAllocation> findByAirportId(Long airportId);

    List<AirportSlotAllocation> findByAirportIdAndSeason(Long airportId, String season);
}
