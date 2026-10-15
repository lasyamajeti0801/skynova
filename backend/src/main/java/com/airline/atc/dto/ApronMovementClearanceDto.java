package com.airline.atc.dto;

import com.airline.atc.enums.ClearanceStatus;
import com.airline.atc.enums.ClearanceType;

import java.time.Instant;

public class ApronMovementClearanceDto {

    private Long id;
    private Long flightId;
    private String flightNumber;
    private ClearanceType clearanceType;
    private String clearanceTypeDescription;
    private String assignedRoute;
    private String issuedByController;
    private String assignedFrequency;
    private String transponderSquawk;
    private ClearanceStatus status;
    private Instant issuedAt;

    public ApronMovementClearanceDto() {
    }

    public ApronMovementClearanceDto(Long id, Long flightId, String flightNumber,
                                    ClearanceType clearanceType, String clearanceTypeDescription,
                                    String assignedRoute, String issuedByController,
                                    String assignedFrequency, String transponderSquawk,
                                    ClearanceStatus status, Instant issuedAt) {
        this.id = id;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.clearanceType = clearanceType;
        this.clearanceTypeDescription = clearanceTypeDescription;
        this.assignedRoute = assignedRoute;
        this.issuedByController = issuedByController;
        this.assignedFrequency = assignedFrequency;
        this.transponderSquawk = transponderSquawk;
        this.status = status;
        this.issuedAt = issuedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public ClearanceType getClearanceType() {
        return clearanceType;
    }

    public void setClearanceType(ClearanceType clearanceType) {
        this.clearanceType = clearanceType;
    }

    public String getClearanceTypeDescription() {
        return clearanceTypeDescription;
    }

    public void setClearanceTypeDescription(String clearanceTypeDescription) {
        this.clearanceTypeDescription = clearanceTypeDescription;
    }

    public String getAssignedRoute() {
        return assignedRoute;
    }

    public void setAssignedRoute(String assignedRoute) {
        this.assignedRoute = assignedRoute;
    }

    public String getIssuedByController() {
        return issuedByController;
    }

    public void setIssuedByController(String issuedByController) {
        this.issuedByController = issuedByController;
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

    public ClearanceStatus getStatus() {
        return status;
    }

    public void setStatus(ClearanceStatus status) {
        this.status = status;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }
}
