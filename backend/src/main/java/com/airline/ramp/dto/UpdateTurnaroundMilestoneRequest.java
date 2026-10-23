package com.airline.ramp.dto;

import com.airline.ramp.enums.TurnaroundMilestoneStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateTurnaroundMilestoneRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    private TurnaroundMilestoneStatus debarkationStatus;
    private TurnaroundMilestoneStatus refuelingStatus;
    private TurnaroundMilestoneStatus cateringStatus;
    private TurnaroundMilestoneStatus cleaningStatus;
    private TurnaroundMilestoneStatus baggageCargoStatus;
    private TurnaroundMilestoneStatus boardingStatus;
    private String criticalPathDelayReason;

    public UpdateTurnaroundMilestoneRequest() {
    }

    public UpdateTurnaroundMilestoneRequest(Long flightId, TurnaroundMilestoneStatus debarkationStatus,
                                           TurnaroundMilestoneStatus refuelingStatus, TurnaroundMilestoneStatus cateringStatus,
                                           TurnaroundMilestoneStatus cleaningStatus, TurnaroundMilestoneStatus baggageCargoStatus,
                                           TurnaroundMilestoneStatus boardingStatus, String criticalPathDelayReason) {
        this.flightId = flightId;
        this.debarkationStatus = debarkationStatus;
        this.refuelingStatus = refuelingStatus;
        this.cateringStatus = cateringStatus;
        this.cleaningStatus = cleaningStatus;
        this.baggageCargoStatus = baggageCargoStatus;
        this.boardingStatus = boardingStatus;
        this.criticalPathDelayReason = criticalPathDelayReason;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public TurnaroundMilestoneStatus getDebarkationStatus() {
        return debarkationStatus;
    }

    public void setDebarkationStatus(TurnaroundMilestoneStatus debarkationStatus) {
        this.debarkationStatus = debarkationStatus;
    }

    public TurnaroundMilestoneStatus getRefuelingStatus() {
        return refuelingStatus;
    }

    public void setRefuelingStatus(TurnaroundMilestoneStatus refuelingStatus) {
        this.refuelingStatus = refuelingStatus;
    }

    public TurnaroundMilestoneStatus getCateringStatus() {
        return cateringStatus;
    }

    public void setCateringStatus(TurnaroundMilestoneStatus cateringStatus) {
        this.cateringStatus = cateringStatus;
    }

    public TurnaroundMilestoneStatus getCleaningStatus() {
        return cleaningStatus;
    }

    public void setCleaningStatus(TurnaroundMilestoneStatus cleaningStatus) {
        this.cleaningStatus = cleaningStatus;
    }

    public TurnaroundMilestoneStatus getBaggageCargoStatus() {
        return baggageCargoStatus;
    }

    public void setBaggageCargoStatus(TurnaroundMilestoneStatus baggageCargoStatus) {
        this.baggageCargoStatus = baggageCargoStatus;
    }

    public TurnaroundMilestoneStatus getBoardingStatus() {
        return boardingStatus;
    }

    public void setBoardingStatus(TurnaroundMilestoneStatus boardingStatus) {
        this.boardingStatus = boardingStatus;
    }

    public String getCriticalPathDelayReason() {
        return criticalPathDelayReason;
    }

    public void setCriticalPathDelayReason(String criticalPathDelayReason) {
        this.criticalPathDelayReason = criticalPathDelayReason;
    }
}
