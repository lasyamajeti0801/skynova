package com.airline.sustainability.repository;

import com.airline.sustainability.entity.SafFuelDepot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SafFuelDepotRepository extends JpaRepository<SafFuelDepot, Long> {

    List<SafFuelDepot> findByAirportId(Long airportId);
}
