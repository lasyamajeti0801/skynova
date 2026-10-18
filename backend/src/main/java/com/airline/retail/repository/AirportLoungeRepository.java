package com.airline.retail.repository;

import com.airline.retail.entity.AirportLounge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AirportLoungeRepository extends JpaRepository<AirportLounge, Long> {

    List<AirportLounge> findByAirportId(Long airportId);
}
