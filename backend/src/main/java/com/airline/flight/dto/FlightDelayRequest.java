package com.airline.flight.dto;

import com.airline.flight.enums.DelayReason;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class FlightDelayRequest {

    @NotNull(message = "Delay minutes is required")
    @Min(value = 5, message = "Delay must be at least 5 minutes")
    private Integer delayMinutes;

    @NotNull(message = "Delay reason is required")
    private DelayReason delayReason;

    private String remarks;

    public FlightDelayRequest() {
    }

    public FlightDelayRequest(Integer delayMinutes, DelayReason delayReason, String remarks) {
        this.delayMinutes = delayMinutes;
        this.delayReason = delayReason;
        this.remarks = remarks;
    }

    public Integer getDelayMinutes() {
        return delayMinutes;
    }

    public void setDelayMinutes(Integer delayMinutes) {
        this.delayMinutes = delayMinutes;
    }

    public DelayReason getDelayReason() {
        return delayReason;
    }

    public void setDelayReason(DelayReason delayReason) {
        this.delayReason = delayReason;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
