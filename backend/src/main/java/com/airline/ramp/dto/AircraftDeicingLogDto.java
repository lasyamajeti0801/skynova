package com.airline.ramp.dto;

import com.airline.ramp.enums.DeicingFluidType;

import java.time.Instant;

public class AircraftDeicingLogDto {

    private Long id;
    private Long flightId;
    private String flightNumber;
    private String deiceBay;
    private DeicingFluidType fluidType;
    private String fluidTypeDescription;
    private String fluidMixRatio;
    private Instant applicationStartTime;
    private Instant applicationEndTime;
    private int holdoverTimeMinutes;
    private Instant holdoverExpiresAt;
    private boolean isHoldoverActive;
    private String technicianSignature;

    public AircraftDeicingLogDto() {
    }

    public AircraftDeicingLogDto(Long id, Long flightId, String flightNumber,
                                String deiceBay, DeicingFluidType fluidType,
                                String fluidTypeDescription, String fluidMixRatio,
                                Instant applicationStartTime, Instant applicationEndTime,
                                int holdoverTimeMinutes, Instant holdoverExpiresAt,
                                boolean isHoldoverActive, String technicianSignature) {
        this.id = id;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.deiceBay = deiceBay;
        this.fluidType = fluidType;
        this.fluidTypeDescription = fluidTypeDescription;
        this.fluidMixRatio = fluidMixRatio;
        this.applicationStartTime = applicationStartTime;
        this.applicationEndTime = applicationEndTime;
        this.holdoverTimeMinutes = holdoverTimeMinutes;
        this.holdoverExpiresAt = holdoverExpiresAt;
        this.isHoldoverActive = isHoldoverActive;
        this.technicianSignature = technicianSignature;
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

    public String getDeiceBay() {
        return deiceBay;
    }

    public void setDeiceBay(String deiceBay) {
        this.deiceBay = deiceBay;
    }

    public DeicingFluidType getFluidType() {
        return fluidType;
    }

    public void setFluidType(DeicingFluidType fluidType) {
        this.fluidType = fluidType;
    }

    public String getFluidTypeDescription() {
        return fluidTypeDescription;
    }

    public void setFluidTypeDescription(String fluidTypeDescription) {
        this.fluidTypeDescription = fluidTypeDescription;
    }

    public String getFluidMixRatio() {
        return fluidMixRatio;
    }

    public void setFluidMixRatio(String fluidMixRatio) {
        this.fluidMixRatio = fluidMixRatio;
    }

    public Instant getApplicationStartTime() {
        return applicationStartTime;
    }

    public void setApplicationStartTime(Instant applicationStartTime) {
        this.applicationStartTime = applicationStartTime;
    }

    public Instant getApplicationEndTime() {
        return applicationEndTime;
    }

    public void setApplicationEndTime(Instant applicationEndTime) {
        this.applicationEndTime = applicationEndTime;
    }

    public int getHoldoverTimeMinutes() {
        return holdoverTimeMinutes;
    }

    public void setHoldoverTimeMinutes(int holdoverTimeMinutes) {
        this.holdoverTimeMinutes = holdoverTimeMinutes;
    }

    public Instant getHoldoverExpiresAt() {
        return holdoverExpiresAt;
    }

    public void setHoldoverExpiresAt(Instant holdoverExpiresAt) {
        this.holdoverExpiresAt = holdoverExpiresAt;
    }

    public boolean isHoldoverActive() {
        return isHoldoverActive;
    }

    public void setHoldoverActive(boolean holdoverActive) {
        isHoldoverActive = holdoverActive;
    }

    public String getTechnicianSignature() {
        return technicianSignature;
    }

    public void setTechnicianSignature(String technicianSignature) {
        this.technicianSignature = technicianSignature;
    }
}
