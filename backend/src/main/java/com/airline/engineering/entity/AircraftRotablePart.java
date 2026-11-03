package com.airline.engineering.entity;

import com.airline.aircraft.entity.Aircraft;
import com.airline.common.entity.BaseEntity;
import com.airline.engineering.enums.PartServiceabilityStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "aircraft_rotable_parts")
public class AircraftRotablePart extends BaseEntity {

    @Column(name = "part_number", nullable = false, length = 40)
    private String partNumber;

    @Column(name = "serial_number", nullable = false, unique = true, length = 40)
    private String serialNumber;

    @Column(name = "part_name", nullable = false, length = 100)
    private String partName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_installed_aircraft_id")
    private Aircraft currentInstalledAircraft;

    @Column(name = "flight_hours_accumulated", nullable = false, precision = 8, scale = 1)
    private BigDecimal flightHoursAccumulated = BigDecimal.ZERO;

    @Column(name = "flight_cycles_accumulated", nullable = false)
    private int flightCyclesAccumulated = 0;

    @Column(name = "time_before_overhaul_hours", nullable = false)
    private int timeBeforeOverhaulHours = 15000;

    @Enumerated(EnumType.STRING)
    @Column(name = "serviceability_status", nullable = false, length = 25)
    private PartServiceabilityStatus serviceabilityStatus = PartServiceabilityStatus.SERVICEABLE;

    public AircraftRotablePart() {
    }

    public AircraftRotablePart(String partNumber, String serialNumber, String partName,
                               Aircraft currentInstalledAircraft, BigDecimal flightHoursAccumulated,
                               int flightCyclesAccumulated, int timeBeforeOverhaulHours,
                               PartServiceabilityStatus serviceabilityStatus) {
        this.partNumber = partNumber;
        this.serialNumber = serialNumber;
        this.partName = partName;
        this.currentInstalledAircraft = currentInstalledAircraft;
        this.flightHoursAccumulated = flightHoursAccumulated != null ? flightHoursAccumulated : BigDecimal.ZERO;
        this.flightCyclesAccumulated = flightCyclesAccumulated;
        this.timeBeforeOverhaulHours = timeBeforeOverhaulHours;
        this.serviceabilityStatus = serviceabilityStatus != null ? serviceabilityStatus : PartServiceabilityStatus.SERVICEABLE;
    }

    public String getPartNumber() {
        return partNumber;
    }

    public void setPartNumber(String partNumber) {
        this.partNumber = partNumber;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public Aircraft getCurrentInstalledAircraft() {
        return currentInstalledAircraft;
    }

    public void setCurrentInstalledAircraft(Aircraft currentInstalledAircraft) {
        this.currentInstalledAircraft = currentInstalledAircraft;
    }

    public BigDecimal getFlightHoursAccumulated() {
        return flightHoursAccumulated;
    }

    public void setFlightHoursAccumulated(BigDecimal flightHoursAccumulated) {
        this.flightHoursAccumulated = flightHoursAccumulated;
    }

    public int getFlightCyclesAccumulated() {
        return flightCyclesAccumulated;
    }

    public void setFlightCyclesAccumulated(int flightCyclesAccumulated) {
        this.flightCyclesAccumulated = flightCyclesAccumulated;
    }

    public int getTimeBeforeOverhaulHours() {
        return timeBeforeOverhaulHours;
    }

    public void setTimeBeforeOverhaulHours(int timeBeforeOverhaulHours) {
        this.timeBeforeOverhaulHours = timeBeforeOverhaulHours;
    }

    public PartServiceabilityStatus getServiceabilityStatus() {
        return serviceabilityStatus;
    }

    public void setServiceabilityStatus(PartServiceabilityStatus serviceabilityStatus) {
        this.serviceabilityStatus = serviceabilityStatus;
    }
}
