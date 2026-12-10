package com.airline.sustainability.dto;

import com.airline.sustainability.enums.CorsiaComplianceStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class FlightEmissionsCorsiaRecordDto {

    private Long id;
    private Long flightId;
    private String flightNumber;
    private String originIata;
    private String destinationIata;
    private BigDecimal fuelBurnedKg;
    private BigDecimal safFuelUsedKg;
    private BigDecimal safPercentage;
    private BigDecimal grossCo2MetricTons;
    private BigDecimal netCo2MetricTons;
    private BigDecimal co2SavedMetricTons;
    private CorsiaComplianceStatus corsiaComplianceStatus;
    private Instant verifiedAt;

    public FlightEmissionsCorsiaRecordDto() {
    }

    public FlightEmissionsCorsiaRecordDto(Long id, Long flightId, String flightNumber,
                                         String originIata, String destinationIata,
                                         BigDecimal fuelBurnedKg, BigDecimal safFuelUsedKg,
                                         BigDecimal safPercentage, BigDecimal grossCo2MetricTons,
                                         BigDecimal netCo2MetricTons, BigDecimal co2SavedMetricTons,
                                         CorsiaComplianceStatus corsiaComplianceStatus,
                                         Instant verifiedAt) {
        this.id = id;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.originIata = originIata;
        this.destinationIata = destinationIata;
        this.fuelBurnedKg = fuelBurnedKg;
        this.safFuelUsedKg = safFuelUsedKg;
        this.safPercentage = safPercentage;
        this.grossCo2MetricTons = grossCo2MetricTons;
        this.netCo2MetricTons = netCo2MetricTons;
        this.co2SavedMetricTons = co2SavedMetricTons;
        this.corsiaComplianceStatus = corsiaComplianceStatus;
        this.verifiedAt = verifiedAt;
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

    public String getOriginIata() {
        return originIata;
    }

    public void setOriginIata(String originIata) {
        this.originIata = originIata;
    }

    public String getDestinationIata() {
        return destinationIata;
    }

    public void setDestinationIata(String destinationIata) {
        this.destinationIata = destinationIata;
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

    public BigDecimal getSafPercentage() {
        return safPercentage;
    }

    public void setSafPercentage(BigDecimal safPercentage) {
        this.safPercentage = safPercentage;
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

    public BigDecimal getCo2SavedMetricTons() {
        return co2SavedMetricTons;
    }

    public void setCo2SavedMetricTons(BigDecimal co2SavedMetricTons) {
        this.co2SavedMetricTons = co2SavedMetricTons;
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
