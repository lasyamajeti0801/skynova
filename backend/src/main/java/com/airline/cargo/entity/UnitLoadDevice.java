package com.airline.cargo.entity;

import com.airline.airline.entity.Airline;
import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import com.airline.cargo.enums.UldServiceability;
import com.airline.cargo.enums.UldType;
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
@Table(name = "unit_load_devices")
public class UnitLoadDevice extends BaseEntity {

    @Column(name = "uld_code", nullable = false, unique = true, length = 20)
    private String uldCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "uld_type", nullable = false, length = 20)
    private UldType uldType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_airline_id", nullable = false)
    private Airline ownerAirline;

    @Column(name = "tare_weight_kg", nullable = false, precision = 8, scale = 2)
    private BigDecimal tareWeightKg;

    @Column(name = "max_gross_weight_kg", nullable = false, precision = 8, scale = 2)
    private BigDecimal maxGrossWeightKg;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "current_airport_id", nullable = false)
    private Airport currentAirport;

    @Column(name = "current_location_ref", length = 50)
    private String currentLocationRef;

    @Enumerated(EnumType.STRING)
    @Column(name = "serviceability_status", nullable = false, length = 20)
    private UldServiceability serviceabilityStatus = UldServiceability.SERVICEABLE;

    public UnitLoadDevice() {
    }

    public UnitLoadDevice(String uldCode, UldType uldType, Airline ownerAirline,
                          BigDecimal tareWeightKg, BigDecimal maxGrossWeightKg,
                          Airport currentAirport, String currentLocationRef,
                          UldServiceability serviceabilityStatus) {
        this.uldCode = uldCode;
        this.uldType = uldType;
        this.ownerAirline = ownerAirline;
        this.tareWeightKg = tareWeightKg;
        this.maxGrossWeightKg = maxGrossWeightKg;
        this.currentAirport = currentAirport;
        this.currentLocationRef = currentLocationRef;
        this.serviceabilityStatus = serviceabilityStatus != null ? serviceabilityStatus : UldServiceability.SERVICEABLE;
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

    public Airline getOwnerAirline() {
        return ownerAirline;
    }

    public void setOwnerAirline(Airline ownerAirline) {
        this.ownerAirline = ownerAirline;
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

    public Airport getCurrentAirport() {
        return currentAirport;
    }

    public void setCurrentAirport(Airport currentAirport) {
        this.currentAirport = currentAirport;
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
