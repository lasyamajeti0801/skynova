package com.airline.navigation.repository;

import com.airline.navigation.entity.NavigationProcedureWaypoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NavigationProcedureWaypointRepository extends JpaRepository<NavigationProcedureWaypoint, Long> {

    List<NavigationProcedureWaypoint> findByProcedureIdOrderBySequenceNumberAsc(Long procedureId);
}
