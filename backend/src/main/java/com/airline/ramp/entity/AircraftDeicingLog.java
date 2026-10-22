package com.airline.ramp.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import com.airline.ramp.enums.DeicingFluidType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "aircraft_deicing_logs")
public class AircraftDeicingLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "deice_bay", nullable = false, length = 30)
    private String deiceBay;

    @Enumerated(EnumType.STRING)
    @Column(name = "fluid_type", nullable = false, length = 20)
    private DeicingFluidType fluidType;

    @Column(name = "fluid_mix_ratio", nullable = false, length = 20)
    private String fluidMixRatio = "50/50";

    @Column(name = "application_start_time", nullable = false)
    private Instant applicationStartTime;

    @Column(name = "application_end_time", nullable = false)
    private Instant applicationEndTime;

    @Column(name = "holdover_time_minutes", nullable = false)
    private int holdoverTimeMinutes = 45;

    @Column(name = "holdover_expires_at", nullable = false)
    private Instant holdoverExpiresAt;

    @Column(name = "technician_signature", nullable = false, length = 100)
    private String technicianSignature;

    public AircraftDeicingLog() {
    }

    public AircraftDeicingLog(Flight flight, String deiceBay, DeicingFluidType fluidType,
                              String fluidMixRatio, Instant applicationStartTime,
                              Instant applicationEndTime, int holdoverTimeMinutes,
                              Instant holdoverExpiresAt, String technicianSignature) {
        this.flight = flight;
        this.deiceBay = deiceBay;
        this.fluidType = fluidType;
        this.fluidMixRatio = fluidMixRatio != null ? fluidMixRatio : "50/50";
        this.applicationStartTime = applicationStartTime;
        this.applicationEndTime = applicationEndTime;
        this.holdoverTimeMinutes = holdoverTimeMinutes;
        this.holdoverExpiresAt = holdoverExpiresAt;
        this.technicianSignature = technicianSignature;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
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

    public String getTechnicianSignature() {
        return technicianSignature;
    }

    public void setTechnicianSignature(String technicianSignature) {
        this.technicianSignature = technicianSignature;
    }
}
