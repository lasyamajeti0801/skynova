package com.airline.dispatch.repository;

import com.airline.dispatch.entity.FlightWaypoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlightWaypointRepository extends JpaRepository<FlightWaypoint, Long> {

    List<FlightWaypoint> findByOperationalFlightPlanIdOrderBySequenceOrderAsc(Long ofpId);
}
