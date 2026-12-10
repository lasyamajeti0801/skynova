package com.airline.dispatch.repository;

import com.airline.dispatch.entity.OperationalFlightPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OperationalFlightPlanRepository extends JpaRepository<OperationalFlightPlan, Long> {

    Optional<OperationalFlightPlan> findByFlightId(Long flightId);

    Optional<OperationalFlightPlan> findByOfpNumber(String ofpNumber);
}
