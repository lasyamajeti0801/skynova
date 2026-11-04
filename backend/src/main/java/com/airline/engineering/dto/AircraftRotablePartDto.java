package com.airline.engineering.dto;

import com.airline.engineering.enums.PartServiceabilityStatus;

import java.math.BigDecimal;

public class AircraftRotablePartDto {

    private Long id;
    private String partNumber;
    private String serialNumber;
    private String partName;
    private Long currentInstalledAircraftId;
    private String tailNumber;
    private BigDecimal flightHoursAccumulated;
    private int flightCyclesAccumulated;
    private int timeBeforeOverhaulHours;
    private PartServiceabilityStatus serviceabilityStatus;
    private String serviceabilityStatusDescription;

    public AircraftRotablePartDto() {
    }

    public AircraftRotablePartDto(Long id, String partNumber, String serialNumber,
                                  String partName, Long currentInstalledAircraftId,
                                  String tailNumber, BigDecimal flightHoursAccumulated,
                                  int flightCyclesAccumulated, int timeBeforeOverhaulHours,
                                  PartServiceabilityStatus serviceabilityStatus,
                                  String serviceabilityStatusDescription) {
        this.id = id;
        this.partNumber = partNumber;
        this.serialNumber = serialNumber;
        this.partName = partName;
        this.currentInstalledAircraftId = currentInstalledAircraftId;
        this.tailNumber = tailNumber;
        this.flightHoursAccumulated = flightHoursAccumulated;
        this.flightCyclesAccumulated = flightCyclesAccumulated;
        this.timeBeforeOverhaulHours = timeBeforeOverhaulHours;
        this.serviceabilityStatus = serviceabilityStatus;
        this.serviceabilityStatusDescription = serviceabilityStatusDescription;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getCurrentInstalledAircraftId() {
        return currentInstalledAircraftId;
    }

    public void setCurrentInstalledAircraftId(Long currentInstalledAircraftId) {
        this.currentInstalledAircraftId = currentInstalledAircraftId;
    }

    public String getTailNumber() {
        return tailNumber;
    }

    public void setTailNumber(String tailNumber) {
        this.tailNumber = tailNumber;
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

    public String getServiceabilityStatusDescription() {
        return serviceabilityStatusDescription;
    }

    public void setServiceabilityStatusDescription(String serviceabilityStatusDescription) {
        this.serviceabilityStatusDescription = serviceabilityStatusDescription;
    }
}
