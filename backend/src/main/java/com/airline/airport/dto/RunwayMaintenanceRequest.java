package com.airline.airport.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class RunwayMaintenanceRequest {

    @NotNull(message = "Runway ID is required")
    private Long runwayId;

    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    private Instant startTime;

    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    private Instant endTime;

    @NotBlank(message = "Maintenance reason is required")
    private String reason;

    public RunwayMaintenanceRequest() {
    }

    public RunwayMaintenanceRequest(Long runwayId, Instant startTime, Instant endTime, String reason) {
        this.runwayId = runwayId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reason = reason;
    }

    public Long getRunwayId() {
        return runwayId;
    }

    public void setRunwayId(Long runwayId) {
        this.runwayId = runwayId;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
