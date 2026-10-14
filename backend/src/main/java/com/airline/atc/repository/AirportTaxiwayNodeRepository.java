package com.airline.atc.repository;

import com.airline.atc.entity.AirportTaxiwayNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AirportTaxiwayNodeRepository extends JpaRepository<AirportTaxiwayNode, Long> {

    List<AirportTaxiwayNode> findByAirportId(Long airportId);

    Optional<AirportTaxiwayNode> findByAirportIdAndNodeIdentifier(Long airportId, String nodeIdentifier);
}
