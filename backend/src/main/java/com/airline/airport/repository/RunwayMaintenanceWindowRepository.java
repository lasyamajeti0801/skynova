package com.airline.airport.repository;

import com.airline.airport.entity.RunwayMaintenanceWindow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Spring Data JPA repository for RunwayMaintenanceWindow entities.
 */
@Repository
public interface RunwayMaintenanceWindowRepository extends JpaRepository<RunwayMaintenanceWindow, Long> {

    List<RunwayMaintenanceWindow> findByRunwayId(Long runwayId);

    @Query("SELECT w FROM RunwayMaintenanceWindow w WHERE w.runway.id = :runwayId " +
           "AND NOT (w.endTime <= :start OR w.startTime >= :end)")
    List<RunwayMaintenanceWindow> findConflictingWindows(
            @Param("runwayId") Long runwayId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    @Query("SELECT COUNT(w) > 0 FROM RunwayMaintenanceWindow w WHERE w.runway.id = :runwayId " +
           "AND NOT (w.endTime <= :start OR w.startTime >= :end)")
    boolean hasActiveMaintenance(
            @Param("runwayId") Long runwayId,
            @Param("start") Instant start,
            @Param("end") Instant end);
}
