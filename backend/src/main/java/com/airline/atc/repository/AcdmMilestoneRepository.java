package com.airline.atc.repository;

import com.airline.atc.entity.AcdmMilestone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AcdmMilestoneRepository extends JpaRepository<AcdmMilestone, Long> {

    Optional<AcdmMilestone> findByFlightId(Long flightId);
}
