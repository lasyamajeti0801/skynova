package com.airline.aircraft.repository;

import com.airline.aircraft.entity.AircraftModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for AircraftModel specs.
 */
@Repository
public interface AircraftModelRepository extends JpaRepository<AircraftModel, Long> {

    Optional<AircraftModel> findByModelName(String modelName);

    boolean existsByModelName(String modelName);
}
