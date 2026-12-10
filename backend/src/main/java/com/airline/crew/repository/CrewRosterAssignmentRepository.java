package com.airline.crew.repository;

import com.airline.crew.entity.CrewRosterAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface CrewRosterAssignmentRepository extends JpaRepository<CrewRosterAssignment, Long> {

    List<CrewRosterAssignment> findByFlightId(Long flightId);

    List<CrewRosterAssignment> findByCrewMemberId(Long crewMemberId);

    Optional<CrewRosterAssignment> findByCrewMemberIdAndFlightId(Long crewMemberId, Long flightId);

    @Query("SELECT r FROM CrewRosterAssignment r WHERE r.crewMember.id = :crewMemberId " +
           "AND r.status != 'CANCELLED' " +
           "AND r.reportTime < :releaseTime AND r.releaseTime > :reportTime")
    List<CrewRosterAssignment> findOverlappingAssignments(
            @Param("crewMemberId") Long crewMemberId,
            @Param("reportTime") Instant reportTime,
            @Param("releaseTime") Instant releaseTime);
}
