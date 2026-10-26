package com.airline.sustainability.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import com.airline.sustainability.enums.CorsiaComplianceStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "flight_emissions_corsia_records")
public class FlightEmissionsCorsiaRecord extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "fuel_burned_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal fuelBurnedKg;

    @Column(name = "saf_fuel_used_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal safFuelUsedKg = BigDecimal.ZERO;

    @Column(name = "gross_co2_metric_tons", nullable = false, precision = 8, scale = 3)
    private BigDecimal grossCo2MetricTons;

    @Column(name = "net_co2_metric_tons", nullable = false, precision = 8, scale = 3)
    private BigDecimal netCo2MetricTons;

    @Enumerated(EnumType.STRING)
    @Column(name = "corsia_compliance_status", nullable = false, length = 20)
    private CorsiaComplianceStatus corsiaComplianceStatus = CorsiaComplianceStatus.COMPLIANT;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    public FlightEmissionsCorsiaRecord() {
    }

    public FlightEmissionsCorsiaRecord(Flight flight, BigDecimal fuelBurnedKg,
                                       BigDecimal safFuelUsedKg, BigDecimal grossCo2MetricTons,
                                       BigDecimal netCo2MetricTons, CorsiaComplianceStatus corsiaComplianceStatus,
                                       Instant verifiedAt) {
        this.flight = flight;
        this.fuelBurnedKg = fuelBurnedKg;
        this.safFuelUsedKg = safFuelUsedKg != null ? safFuelUsedKg : BigDecimal.ZERO;
        this.grossCo2MetricTons = grossCo2MetricTons;
        this.netCo2MetricTons = netCo2MetricTons;
        this.corsiaComplianceStatus = corsiaComplianceStatus != null ? corsiaComplianceStatus : CorsiaComplianceStatus.COMPLIANT;
        this.verifiedAt = verifiedAt;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public BigDecimal getFuelBurnedKg() {
        return fuelBurnedKg;
    }

    public void setFuelBurnedKg(BigDecimal fuelBurnedKg) {
        this.fuelBurnedKg = fuelBurnedKg;
    }

    public BigDecimal getSafFuelUsedKg() {
        return safFuelUsedKg;
    }

    public void setSafFuelUsedKg(BigDecimal safFuelUsedKg) {
        this.safFuelUsedKg = safFuelUsedKg;
    }

    public BigDecimal getGrossCo2MetricTons() {
        return grossCo2MetricTons;
    }

    public void setGrossCo2MetricTons(BigDecimal grossCo2MetricTons) {
        this.grossCo2MetricTons = grossCo2MetricTons;
    }

    public BigDecimal getNetCo2MetricTons() {
        return netCo2MetricTons;
    }

    public void setNetCo2MetricTons(BigDecimal netCo2MetricTons) {
        this.netCo2MetricTons = netCo2MetricTons;
    }

    public CorsiaComplianceStatus getCorsiaComplianceStatus() {
        return corsiaComplianceStatus;
    }

    public void setCorsiaComplianceStatus(CorsiaComplianceStatus corsiaComplianceStatus) {
        this.corsiaComplianceStatus = corsiaComplianceStatus;
    }

    public Instant getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(Instant verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
}
