package com.airline.sustainability.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class RecordFlightEmissionsRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotNull(message = "Fuel burned in kg is required")
    private BigDecimal fuelBurnedKg;

    private BigDecimal safFuelUsedKg = BigDecimal.ZERO;

    public RecordFlightEmissionsRequest() {
    }

    public RecordFlightEmissionsRequest(Long flightId, BigDecimal fuelBurnedKg, BigDecimal safFuelUsedKg) {
        this.flightId = flightId;
        this.fuelBurnedKg = fuelBurnedKg;
        this.safFuelUsedKg = safFuelUsedKg != null ? safFuelUsedKg : BigDecimal.ZERO;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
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
}
