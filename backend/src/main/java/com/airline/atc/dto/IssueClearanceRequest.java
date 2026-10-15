package com.airline.atc.dto;

import com.airline.atc.enums.ClearanceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IssueClearanceRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotNull(message = "Clearance type is required")
    private ClearanceType clearanceType;

    @NotBlank(message = "Assigned taxiway route is required")
    private String assignedRoute;

    private String assignedFrequency;
    private String transponderSquawk;

    public IssueClearanceRequest() {
    }

    public IssueClearanceRequest(Long flightId, ClearanceType clearanceType, String assignedRoute,
                                 String assignedFrequency, String transponderSquawk) {
        this.flightId = flightId;
        this.clearanceType = clearanceType;
        this.assignedRoute = assignedRoute;
        this.assignedFrequency = assignedFrequency;
        this.transponderSquawk = transponderSquawk;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public ClearanceType getClearanceType() {
        return clearanceType;
    }

    public void setClearanceType(ClearanceType clearanceType) {
        this.clearanceType = clearanceType;
    }

    public String getAssignedRoute() {
        return assignedRoute;
    }

    public void setAssignedRoute(String assignedRoute) {
        this.assignedRoute = assignedRoute;
    }

    public String getAssignedFrequency() {
        return assignedFrequency;
    }

    public void setAssignedFrequency(String assignedFrequency) {
        this.assignedFrequency = assignedFrequency;
    }

    public String getTransponderSquawk() {
        return transponderSquawk;
    }

    public void setTransponderSquawk(String transponderSquawk) {
        this.transponderSquawk = transponderSquawk;
    }
}
