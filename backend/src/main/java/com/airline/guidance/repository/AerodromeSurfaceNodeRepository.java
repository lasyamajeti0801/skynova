package com.airline.guidance.repository;

import com.airline.guidance.entity.AerodromeSurfaceNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AerodromeSurfaceNodeRepository extends JpaRepository<AerodromeSurfaceNode, Long> {

    List<AerodromeSurfaceNode> findByAirportId(Long airportId);
}
