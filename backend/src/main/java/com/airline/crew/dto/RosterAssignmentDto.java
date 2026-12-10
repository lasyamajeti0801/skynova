package com.airline.crew.dto;

import com.airline.crew.enums.CrewRole;
import com.airline.crew.enums.RosterStatus;

import java.time.Instant;

public class RosterAssignmentDto {

    private Long id;
    private Long crewMemberId;
    private String employeeId;
    private String crewName;
    private CrewRole roleOnFlight;
    private Long flightId;
    private String flightNumber;
    private Instant reportTime;
    private Instant releaseTime;
    private int dutyDurationMinutes;
    private RosterStatus status;

    public RosterAssignmentDto() {
    }

    public RosterAssignmentDto(Long id, Long crewMemberId, String employeeId, String crewName,
                               CrewRole roleOnFlight, Long flightId, String flightNumber,
                               Instant reportTime, Instant releaseTime, int dutyDurationMinutes,
                               RosterStatus status) {
        this.id = id;
        this.crewMemberId = crewMemberId;
        this.employeeId = employeeId;
        this.crewName = crewName;
        this.roleOnFlight = roleOnFlight;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.reportTime = reportTime;
        this.releaseTime = releaseTime;
        this.dutyDurationMinutes = dutyDurationMinutes;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCrewMemberId() {
        return crewMemberId;
    }

    public void setCrewMemberId(Long crewMemberId) {
        this.crewMemberId = crewMemberId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getCrewName() {
        return crewName;
    }

    public void setCrewName(String crewName) {
        this.crewName = crewName;
    }

    public CrewRole getRoleOnFlight() {
        return roleOnFlight;
    }

    public void setRoleOnFlight(CrewRole roleOnFlight) {
        this.roleOnFlight = roleOnFlight;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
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
