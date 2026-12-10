package com.airline.crew.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.crew.enums.CrewRole;
import com.airline.crew.enums.RosterStatus;
import com.airline.flight.entity.Flight;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(
        name = "crew_roster_assignments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"crew_member_id", "flight_id"})
)
public class CrewRosterAssignment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crew_member_id", nullable = false)
    private CrewMember crewMember;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_on_flight", nullable = false, length = 30)
    private CrewRole roleOnFlight;

    @Column(name = "report_time", nullable = false)
    private Instant reportTime;

    @Column(name = "release_time", nullable = false)
    private Instant releaseTime;

    @Column(name = "duty_duration_minutes", nullable = false)
    private int dutyDurationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RosterStatus status = RosterStatus.SCHEDULED;

    public CrewRosterAssignment() {
    }

    public CrewRosterAssignment(CrewMember crewMember, Flight flight, CrewRole roleOnFlight,
                                Instant reportTime, Instant releaseTime, int dutyDurationMinutes) {
        this.crewMember = crewMember;
        this.flight = flight;
        this.roleOnFlight = roleOnFlight;
        this.reportTime = reportTime;
        this.releaseTime = releaseTime;
        this.dutyDurationMinutes = dutyDurationMinutes;
        this.status = RosterStatus.SCHEDULED;
    }

    public CrewMember getCrewMember() {
        return crewMember;
    }

    public void setCrewMember(CrewMember crewMember) {
        this.crewMember = crewMember;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public CrewRole getRoleOnFlight() {
        return roleOnFlight;
    }

    public void setRoleOnFlight(CrewRole roleOnFlight) {
        this.roleOnFlight = roleOnFlight;
    }

    public Instant getReportTime() {
        return reportTime;
    }

    public void setReportTime(Instant reportTime) {
        this.reportTime = reportTime;
    }

    public Instant getReleaseTime() {
        return releaseTime;
    }

    public void setReleaseTime(Instant releaseTime) {
        this.releaseTime = releaseTime;
    }

    public int getDutyDurationMinutes() {
        return dutyDurationMinutes;
    }

    public void setDutyDurationMinutes(int dutyDurationMinutes) {
        this.dutyDurationMinutes = dutyDurationMinutes;
    }

    public RosterStatus getStatus() {
        return status;
    }

    public void setStatus(RosterStatus status) {
        this.status = status;
    }
}
