package com.airline.cargo.dto;

import com.airline.cargo.enums.UldServiceability;
import com.airline.cargo.enums.UldType;

import java.math.BigDecimal;

public class UnitLoadDeviceDto {

    private Long id;
    private String uldCode;
    private UldType uldType;
    private String uldTypeDescription;
    private Long ownerAirlineId;
    private String ownerAirlineCode;
    private BigDecimal tareWeightKg;
    private BigDecimal maxGrossWeightKg;
    private Long currentAirportId;
    private String currentAirportIata;
    private String currentLocationRef;
    private UldServiceability serviceabilityStatus;

    public UnitLoadDeviceDto() {
    }

    public UnitLoadDeviceDto(Long id, String uldCode, UldType uldType,
                             String uldTypeDescription, Long ownerAirlineId,
                             String ownerAirlineCode, BigDecimal tareWeightKg,
                             BigDecimal maxGrossWeightKg, Long currentAirportId,
                             String currentAirportIata, String currentLocationRef,
                             UldServiceability serviceabilityStatus) {
        this.id = id;
        this.uldCode = uldCode;
        this.uldType = uldType;
        this.uldTypeDescription = uldTypeDescription;
        this.ownerAirlineId = ownerAirlineId;
        this.ownerAirlineCode = ownerAirlineCode;
        this.tareWeightKg = tareWeightKg;
        this.maxGrossWeightKg = maxGrossWeightKg;
        this.currentAirportId = currentAirportId;
        this.currentAirportIata = currentAirportIata;
        this.currentLocationRef = currentLocationRef;
        this.serviceabilityStatus = serviceabilityStatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUldCode() {
        return uldCode;
    }

    public void setUldCode(String uldCode) {
        this.uldCode = uldCode;
    }

    public UldType getUldType() {
        return uldType;
    }

    public void setUldType(UldType uldType) {
        this.uldType = uldType;
    }

    public String getUldTypeDescription() {
        return uldTypeDescription;
    }

    public void setUldTypeDescription(String uldTypeDescription) {
        this.uldTypeDescription = uldTypeDescription;
    }

    public Long getOwnerAirlineId() {
        return ownerAirlineId;
    }

    public void setOwnerAirlineId(Long ownerAirlineId) {
        this.ownerAirlineId = ownerAirlineId;
    }

    public String getOwnerAirlineCode() {
        return ownerAirlineCode;
    }

    public void setOwnerAirlineCode(String ownerAirlineCode) {
        this.ownerAirlineCode = ownerAirlineCode;
    }

    public BigDecimal getTareWeightKg() {
        return tareWeightKg;
    }

    public void setTareWeightKg(BigDecimal tareWeightKg) {
        this.tareWeightKg = tareWeightKg;
    }

    public BigDecimal getMaxGrossWeightKg() {
        return maxGrossWeightKg;
    }

    public void setMaxGrossWeightKg(BigDecimal maxGrossWeightKg) {
        this.maxGrossWeightKg = maxGrossWeightKg;
    }

    public Long getCurrentAirportId() {
        return currentAirportId;
    }

    public void setCurrentAirportId(Long currentAirportId) {
        this.currentAirportId = currentAirportId;
    }

    public String getCurrentAirportIata() {
        return currentAirportIata;
    }

    public void setCurrentAirportIata(String currentAirportIata) {
        this.currentAirportIata = currentAirportIata;
    }

    public String getCurrentLocationRef() {
        return currentLocationRef;
    }

    public void setCurrentLocationRef(String currentLocationRef) {
        this.currentLocationRef = currentLocationRef;
    }

    public UldServiceability getServiceabilityStatus() {
        return serviceabilityStatus;
    }

    public void setServiceabilityStatus(UldServiceability serviceabilityStatus) {
        this.serviceabilityStatus = serviceabilityStatus;
    }
}
