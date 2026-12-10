package com.airline.brs.repository;

import com.airline.brs.entity.SecurityScreeningLane;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityScreeningLaneRepository extends JpaRepository<SecurityScreeningLane, Long> {

    List<SecurityScreeningLane> findByAirportId(Long airportId);
}
