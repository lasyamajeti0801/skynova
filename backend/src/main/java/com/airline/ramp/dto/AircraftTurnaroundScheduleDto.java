package com.airline.ramp.dto;

import com.airline.ramp.enums.TurnaroundMilestoneStatus;

import java.time.Instant;

public class AircraftTurnaroundScheduleDto {

    private Long id;
    private Long flightId;
    private String flightNumber;
    private String originIata;
    private String destinationIata;
    private int turnaroundTargetMinutes;
    private Instant chocksOnTime;
    private Instant chocksOffTime;
    private TurnaroundMilestoneStatus debarkationStatus;
    private TurnaroundMilestoneStatus refuelingStatus;
    private TurnaroundMilestoneStatus cateringStatus;
    private TurnaroundMilestoneStatus cleaningStatus;
    private TurnaroundMilestoneStatus baggageCargoStatus;
    private TurnaroundMilestoneStatus boardingStatus;
    private String criticalPathDelayReason;
    private int completionPercentage;

    public AircraftTurnaroundScheduleDto() {
    }

    public AircraftTurnaroundScheduleDto(Long id, Long flightId, String flightNumber,
                                         String originIata, String destinationIata,
                                         int turnaroundTargetMinutes, Instant chocksOnTime,
                                         Instant chocksOffTime, TurnaroundMilestoneStatus debarkationStatus,
                                         TurnaroundMilestoneStatus refuelingStatus, TurnaroundMilestoneStatus cateringStatus,
                                         TurnaroundMilestoneStatus cleaningStatus, TurnaroundMilestoneStatus baggageCargoStatus,
                                         TurnaroundMilestoneStatus boardingStatus, String criticalPathDelayReason,
                                         int completionPercentage) {
        this.id = id;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.originIata = originIata;
        this.destinationIata = destinationIata;
        this.turnaroundTargetMinutes = turnaroundTargetMinutes;
        this.chocksOnTime = chocksOnTime;
        this.chocksOffTime = chocksOffTime;
        this.debarkationStatus = debarkationStatus;
        this.refuelingStatus = refuelingStatus;
        this.cateringStatus = cateringStatus;
        this.cleaningStatus = cleaningStatus;
        this.baggageCargoStatus = baggageCargoStatus;
        this.boardingStatus = boardingStatus;
        this.criticalPathDelayReason = criticalPathDelayReason;
        this.completionPercentage = completionPercentage;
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

    public String getOriginIata() {
        return originIata;
    }

    public void setOriginIata(String originIata) {
        this.originIata = originIata;
    }

    public String getDestinationIata() {
        return destinationIata;
    }

    public void setDestinationIata(String destinationIata) {
        this.destinationIata = destinationIata;
    }

    public int getTurnaroundTargetMinutes() {
        return turnaroundTargetMinutes;
    }

    public void setTurnaroundTargetMinutes(int turnaroundTargetMinutes) {
        this.turnaroundTargetMinutes = turnaroundTargetMinutes;
    }

    public Instant getChocksOnTime() {
        return chocksOnTime;
    }

    public void setChocksOnTime(Instant chocksOnTime) {
        this.chocksOnTime = chocksOnTime;
    }

    public Instant getChocksOffTime() {
        return chocksOffTime;
    }

    public void setChocksOffTime(Instant chocksOffTime) {
        this.chocksOffTime = chocksOffTime;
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

    public int getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(int completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
}
