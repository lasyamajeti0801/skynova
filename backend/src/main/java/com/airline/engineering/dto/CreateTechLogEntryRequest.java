package com.airline.engineering.dto;

import com.airline.engineering.enums.MelCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateTechLogEntryRequest {

    @NotNull(message = "Aircraft ID is required")
    private Long aircraftId;

    private Long flightId;

    @NotBlank(message = "Defect description is required")
    private String defectDescription;

    private String melItemReference;

    private MelCategory melRectificationCategory;

    private String correctiveActionTaken;

    private String licensedEngineerLicenseNumber;

    private boolean isDeferralOpen = false;

    public CreateTechLogEntryRequest() {
    }

    public CreateTechLogEntryRequest(Long aircraftId, Long flightId, String defectDescription,
                                    String melItemReference, MelCategory melRectificationCategory,
                                    String correctiveActionTaken, String licensedEngineerLicenseNumber,
                                    boolean isDeferralOpen) {
        this.aircraftId = aircraftId;
        this.flightId = flightId;
        this.defectDescription = defectDescription;
        this.melItemReference = melItemReference;
        this.melRectificationCategory = melRectificationCategory;
        this.correctiveActionTaken = correctiveActionTaken;
        this.licensedEngineerLicenseNumber = licensedEngineerLicenseNumber;
        this.isDeferralOpen = isDeferralOpen;
    }

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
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
}
