package com.airline.maintenance.repository;

import com.airline.maintenance.entity.AircraftMaintenanceLog;
import com.airline.maintenance.enums.MaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AircraftMaintenanceLogRepository extends JpaRepository<AircraftMaintenanceLog, Long> {

    List<AircraftMaintenanceLog> findByAircraftIdOrderByReportedAtDesc(Long aircraftId);

    Optional<AircraftMaintenanceLog> findByLogNumber(String logNumber);

    List<AircraftMaintenanceLog> findByStatusOrderByReportedAtDesc(MaintenanceStatus status);

    @Query("SELECT COUNT(m) FROM AircraftMaintenanceLog m WHERE m.aircraft.id = :aircraftId " +
           "AND m.grounding = true AND m.status != 'CLOSED'")
    long countActiveGroundingLogsByAircraftId(@Param("aircraftId") Long aircraftId);
}
