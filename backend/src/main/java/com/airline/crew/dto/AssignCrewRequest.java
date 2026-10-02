package com.airline.crew.dto;

import com.airline.crew.enums.CrewRole;
import jakarta.validation.constraints.NotNull;

public class AssignCrewRequest {

    @NotNull(message = "Crew member ID is required")
    private Long crewMemberId;

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotNull(message = "Role on flight is required")
    private CrewRole roleOnFlight;

    public AssignCrewRequest() {
    }

    public AssignCrewRequest(Long crewMemberId, Long flightId, CrewRole roleOnFlight) {
        this.crewMemberId = crewMemberId;
        this.flightId = flightId;
        this.roleOnFlight = roleOnFlight;
    }

    public Long getCrewMemberId() {
        return crewMemberId;
    }

    public void setCrewMemberId(Long crewMemberId) {
        this.crewMemberId = crewMemberId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public CrewRole getRoleOnFlight() {
        return roleOnFlight;
    }

    public void setRoleOnFlight(CrewRole roleOnFlight) {
        this.roleOnFlight = roleOnFlight;
    }
}
