package com.airline.dispatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class GenerateOfpRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    private String plannedFlightLevel = "FL370";
    private int costIndex = 45;

    @NotNull(message = "Trip fuel is required")
    private BigDecimal tripFuelKg;

    @NotBlank(message = "Alternate airport is required")
    private String alternateAirportIata;

    private int etopsRuleMinutes = 180;
    private BigDecimal extraHoldingFuelKg = BigDecimal.ZERO;

    public GenerateOfpRequest() {
    }

    public GenerateOfpRequest(Long flightId, String plannedFlightLevel, int costIndex,
                              BigDecimal tripFuelKg, String alternateAirportIata,
                              int etopsRuleMinutes, BigDecimal extraHoldingFuelKg) {
        this.flightId = flightId;
        this.plannedFlightLevel = plannedFlightLevel != null ? plannedFlightLevel : "FL370";
        this.costIndex = costIndex > 0 ? costIndex : 45;
        this.tripFuelKg = tripFuelKg;
        this.alternateAirportIata = alternateAirportIata;
        this.etopsRuleMinutes = etopsRuleMinutes;
        this.extraHoldingFuelKg = extraHoldingFuelKg != null ? extraHoldingFuelKg : BigDecimal.ZERO;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getPlannedFlightLevel() {
        return plannedFlightLevel;
    }

    public void setPlannedFlightLevel(String plannedFlightLevel) {
        this.plannedFlightLevel = plannedFlightLevel;
    }

    public int getCostIndex() {
        return costIndex;
    }

    public void setCostIndex(int costIndex) {
        this.costIndex = costIndex;
    }

    public BigDecimal getTripFuelKg() {
        return tripFuelKg;
    }

    public void setTripFuelKg(BigDecimal tripFuelKg) {
        this.tripFuelKg = tripFuelKg;
    }

    public String getAlternateAirportIata() {
        return alternateAirportIata;
    }

    public void setAlternateAirportIata(String alternateAirportIata) {
        this.alternateAirportIata = alternateAirportIata;
    }

    public int getEtopsRuleMinutes() {
        return etopsRuleMinutes;
    }

    public void setEtopsRuleMinutes(int etopsRuleMinutes) {
        this.etopsRuleMinutes = etopsRuleMinutes;
    }

    public BigDecimal getExtraHoldingFuelKg() {
        return extraHoldingFuelKg;
    }

    public void setExtraHoldingFuelKg(BigDecimal extraHoldingFuelKg) {
        this.extraHoldingFuelKg = extraHoldingFuelKg;
    }
}
