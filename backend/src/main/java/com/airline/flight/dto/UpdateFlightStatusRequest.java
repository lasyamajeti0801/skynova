package com.airline.flight.dto;

import com.airline.flight.enums.FlightStatus;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class UpdateFlightStatusRequest {

    @NotNull(message = "Target status is required")
    private FlightStatus targetStatus;

    private Instant actualEventTime;
    private String remarks;

    public UpdateFlightStatusRequest() {
    }

    public UpdateFlightStatusRequest(FlightStatus targetStatus, Instant actualEventTime, String remarks) {
        this.targetStatus = targetStatus;
        this.actualEventTime = actualEventTime;
        this.remarks = remarks;
    }

    public FlightStatus getTargetStatus() {
        return targetStatus;
    }

    public void setTargetStatus(FlightStatus targetStatus) {
        this.targetStatus = targetStatus;
    }

    public Instant getActualEventTime() {
        return actualEventTime;
    }

    public void setActualEventTime(Instant actualEventTime) {
        this.actualEventTime = actualEventTime;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
