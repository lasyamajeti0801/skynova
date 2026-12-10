package com.airline.flight.dto;

import java.time.Instant;

public class FlightTurnaroundDto {

    private Long id;
    private Long flightId;
    private String flightNumber;
    private Long aircraftId;
    private String aircraftRegistration;
    private Long gateId;
    private String gateNumber;
    private Instant targetDepartureTime;
    private boolean cleaningCompleted;
    private boolean refuelingCompleted;
    private boolean cateringCompleted;
    private boolean baggageLoaded;
    private boolean boardingCommenced;
    private int completionPercentage;
    private String turnaroundNotes;

    public FlightTurnaroundDto() {
    }

    public FlightTurnaroundDto(Long id, Long flightId, String flightNumber, Long aircraftId,
                               String aircraftRegistration, Long gateId, String gateNumber,
                               Instant targetDepartureTime, boolean cleaningCompleted,
                               boolean refuelingCompleted, boolean cateringCompleted,
                               boolean baggageLoaded, boolean boardingCommenced,
                               int completionPercentage, String turnaroundNotes) {
        this.id = id;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.aircraftId = aircraftId;
        this.aircraftRegistration = aircraftRegistration;
        this.gateId = gateId;
        this.gateNumber = gateNumber;
        this.targetDepartureTime = targetDepartureTime;
        this.cleaningCompleted = cleaningCompleted;
        this.refuelingCompleted = refuelingCompleted;
        this.cateringCompleted = cateringCompleted;
        this.baggageLoaded = baggageLoaded;
        this.boardingCommenced = boardingCommenced;
        this.completionPercentage = completionPercentage;
        this.turnaroundNotes = turnaroundNotes;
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

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
    }

    public String getAircraftRegistration() {
        return aircraftRegistration;
    }

    public void setAircraftRegistration(String aircraftRegistration) {
        this.aircraftRegistration = aircraftRegistration;
    }

    public Long getGateId() {
        return gateId;
    }

    public void setGateId(Long gateId) {
        this.gateId = gateId;
    }

    public String getGateNumber() {
        return gateNumber;
    }

    public void setGateNumber(String gateNumber) {
        this.gateNumber = gateNumber;
    }

    public Instant getTargetDepartureTime() {
        return targetDepartureTime;
    }

    public void setTargetDepartureTime(Instant targetDepartureTime) {
        this.targetDepartureTime = targetDepartureTime;
    }

    public boolean isCleaningCompleted() {
        return cleaningCompleted;
    }

    public void setCleaningCompleted(boolean cleaningCompleted) {
        this.cleaningCompleted = cleaningCompleted;
    }

    public boolean isRefuelingCompleted() {
        return refuelingCompleted;
    }

    public void setRefuelingCompleted(boolean refuelingCompleted) {
        this.refuelingCompleted = refuelingCompleted;
    }

    public boolean isCateringCompleted() {
        return cateringCompleted;
    }

    public void setCateringCompleted(boolean cateringCompleted) {
        this.cateringCompleted = cateringCompleted;
    }

    public boolean isBaggageLoaded() {
        return baggageLoaded;
    }

    public void setBaggageLoaded(boolean baggageLoaded) {
        this.baggageLoaded = baggageLoaded;
    }

    public boolean isBoardingCommenced() {
        return boardingCommenced;
    }

    public void setBoardingCommenced(boolean boardingCommenced) {
        this.boardingCommenced = boardingCommenced;
    }

    public int getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(int completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public String getTurnaroundNotes() {
        return turnaroundNotes;
    }

    public void setTurnaroundNotes(String turnaroundNotes) {
        this.turnaroundNotes = turnaroundNotes;
    }
}
