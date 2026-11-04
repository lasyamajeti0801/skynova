package com.airline.engineering.dto;

import com.airline.engineering.enums.MelCategory;

import java.time.Instant;

public class AircraftTechLogEntryDto {

    private Long id;
    private Long aircraftId;
    private String tailNumber;
    private String logNumber;
    private Long flightId;
    private String flightNumber;
    private String defectDescription;
    private String melItemReference;
    private MelCategory melRectificationCategory;
    private String melCategoryDescription;
    private String correctiveActionTaken;
    private String licensedEngineerLicenseNumber;
    private boolean isDeferralOpen;
    private Instant createdAt;

    public AircraftTechLogEntryDto() {
    }

    public AircraftTechLogEntryDto(Long id, Long aircraftId, String tailNumber,
                                  String logNumber, Long flightId, String flightNumber,
                                  String defectDescription, String melItemReference,
                                  MelCategory melRectificationCategory, String melCategoryDescription,
                                  String correctiveActionTaken, String licensedEngineerLicenseNumber,
                                  boolean isDeferralOpen, Instant createdAt) {
        this.id = id;
        this.aircraftId = aircraftId;
        this.tailNumber = tailNumber;
        this.logNumber = logNumber;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.defectDescription = defectDescription;
        this.melItemReference = melItemReference;
        this.melRectificationCategory = melRectificationCategory;
        this.melCategoryDescription = melCategoryDescription;
        this.correctiveActionTaken = correctiveActionTaken;
        this.licensedEngineerLicenseNumber = licensedEngineerLicenseNumber;
        this.isDeferralOpen = isDeferralOpen;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
    }

    public String getTailNumber() {
        return tailNumber;
    }

    public void setTailNumber(String tailNumber) {
        this.tailNumber = tailNumber;
    }

    public String getLogNumber() {
        return logNumber;
    }

    public void setLogNumber(String logNumber) {
        this.logNumber = logNumber;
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

    public String getDefectDescription() {
        return defectDescription;
    }

    public void setDefectDescription(String defectDescription) {
        this.defectDescription = defectDescription;
    }

    public String getMelItemReference() {
        return melItemReference;
    }

    public void setMelItemReference(String melItemReference) {
        this.melItemReference = melItemReference;
    }

    public MelCategory getMelRectificationCategory() {
        return melRectificationCategory;
    }

    public void setMelRectificationCategory(MelCategory melRectificationCategory) {
        this.melRectificationCategory = melRectificationCategory;
    }

    public String getMelCategoryDescription() {
        return melCategoryDescription;
    }

    public void setMelCategoryDescription(String melCategoryDescription) {
        this.melCategoryDescription = melCategoryDescription;
    }

    public String getCorrectiveActionTaken() {
        return correctiveActionTaken;
    }

    public void setCorrectiveActionTaken(String correctiveActionTaken) {
        this.correctiveActionTaken = correctiveActionTaken;
    }

    public String getLicensedEngineerLicenseNumber() {
        return licensedEngineerLicenseNumber;
    }

    public void setLicensedEngineerLicenseNumber(String licensedEngineerLicenseNumber) {
        this.licensedEngineerLicenseNumber = licensedEngineerLicenseNumber;
    }

    public boolean isDeferralOpen() {
        return isDeferralOpen;
    }

    public void setDeferralOpen(boolean deferralOpen) {
        isDeferralOpen = deferralOpen;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
