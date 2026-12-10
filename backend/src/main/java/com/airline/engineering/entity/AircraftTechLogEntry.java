package com.airline.engineering.entity;

import com.airline.aircraft.entity.Aircraft;
import com.airline.common.entity.BaseEntity;
import com.airline.engineering.enums.MelCategory;
import com.airline.flight.entity.Flight;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "aircraft_tech_log_entries")
public class AircraftTechLogEntry extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(name = "log_number", nullable = false, unique = true, length = 30)
    private String logNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id")
    private Flight flight;

    @Column(name = "defect_description", nullable = false, columnDefinition = "TEXT")
    private String defectDescription;

    @Column(name = "mel_item_reference", length = 30)
    private String melItemReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "mel_rectification_category", length = 10)
    private MelCategory melRectificationCategory;

    @Column(name = "corrective_action_taken", columnDefinition = "TEXT")
    private String correctiveActionTaken;

    @Column(name = "licensed_engineer_license_number", length = 30)
    private String licensedEngineerLicenseNumber;

    @Column(name = "is_deferral_open", nullable = false)
    private boolean isDeferralOpen = false;

    public AircraftTechLogEntry() {
    }

    public AircraftTechLogEntry(Aircraft aircraft, String logNumber, Flight flight,
                                String defectDescription, String melItemReference,
                                MelCategory melRectificationCategory, String correctiveActionTaken,
                                String licensedEngineerLicenseNumber, boolean isDeferralOpen) {
        this.aircraft = aircraft;
        this.logNumber = logNumber;
        this.flight = flight;
        this.defectDescription = defectDescription;
        this.melItemReference = melItemReference;
        this.melRectificationCategory = melRectificationCategory;
        this.correctiveActionTaken = correctiveActionTaken;
        this.licensedEngineerLicenseNumber = licensedEngineerLicenseNumber;
        this.isDeferralOpen = isDeferralOpen;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    public String getLogNumber() {
        return logNumber;
    }

    public void setLogNumber(String logNumber) {
        this.logNumber = logNumber;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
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
