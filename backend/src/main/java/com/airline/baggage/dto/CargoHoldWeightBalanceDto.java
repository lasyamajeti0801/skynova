package com.airline.baggage.dto;

import java.math.BigDecimal;

public class CargoHoldWeightBalanceDto {

    private Long flightId;
    private String flightNumber;
    private String aircraftModel;
    private String aircraftRegistration;
    private BigDecimal forwardHoldWeightKg;
    private BigDecimal aftHoldWeightKg;
    private BigDecimal bulkHoldWeightKg;
    private BigDecimal totalBaggageWeightKg;
    private BigDecimal estimatedPassengerWeightKg;
    private BigDecimal totalPayloadWeightKg;
    private BigDecimal maxCargoCapacityKg;
    private BigDecimal maxTakeoffWeightKg;
    private BigDecimal centerOfGravityMacPercent;
    private String balanceStatus; // "OPTIMAL", "FORWARD_HEAVY", "AFT_HEAVY", "OVERWEIGHT"
    private boolean flightCleared;

    public CargoHoldWeightBalanceDto() {
    }

    public CargoHoldWeightBalanceDto(Long flightId, String flightNumber, String aircraftModel,
                                     String aircraftRegistration, BigDecimal forwardHoldWeightKg,
                                     BigDecimal aftHoldWeightKg, BigDecimal bulkHoldWeightKg,
                                     BigDecimal totalBaggageWeightKg, BigDecimal estimatedPassengerWeightKg,
                                     BigDecimal totalPayloadWeightKg, BigDecimal maxCargoCapacityKg,
                                     BigDecimal maxTakeoffWeightKg, BigDecimal centerOfGravityMacPercent,
                                     String balanceStatus, boolean flightCleared) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.aircraftModel = aircraftModel;
        this.aircraftRegistration = aircraftRegistration;
        this.forwardHoldWeightKg = forwardHoldWeightKg;
        this.aftHoldWeightKg = aftHoldWeightKg;
        this.bulkHoldWeightKg = bulkHoldWeightKg;
        this.totalBaggageWeightKg = totalBaggageWeightKg;
        this.estimatedPassengerWeightKg = estimatedPassengerWeightKg;
        this.totalPayloadWeightKg = totalPayloadWeightKg;
        this.maxCargoCapacityKg = maxCargoCapacityKg;
        this.maxTakeoffWeightKg = maxTakeoffWeightKg;
        this.centerOfGravityMacPercent = centerOfGravityMacPercent;
        this.balanceStatus = balanceStatus;
        this.flightCleared = flightCleared;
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

    public String getAircraftModel() {
        return aircraftModel;
    }

    public void setAircraftModel(String aircraftModel) {
        this.aircraftModel = aircraftModel;
    }

    public String getAircraftRegistration() {
        return aircraftRegistration;
    }

    public void setAircraftRegistration(String aircraftRegistration) {
        this.aircraftRegistration = aircraftRegistration;
    }

    public BigDecimal getForwardHoldWeightKg() {
        return forwardHoldWeightKg;
    }

    public void setForwardHoldWeightKg(BigDecimal forwardHoldWeightKg) {
        this.forwardHoldWeightKg = forwardHoldWeightKg;
    }

    public BigDecimal getAftHoldWeightKg() {
        return aftHoldWeightKg;
    }

    public void setAftHoldWeightKg(BigDecimal aftHoldWeightKg) {
        this.aftHoldWeightKg = aftHoldWeightKg;
    }

    public BigDecimal getBulkHoldWeightKg() {
        return bulkHoldWeightKg;
    }

    public void setBulkHoldWeightKg(BigDecimal bulkHoldWeightKg) {
        this.bulkHoldWeightKg = bulkHoldWeightKg;
    }

    public BigDecimal getTotalBaggageWeightKg() {
        return totalBaggageWeightKg;
    }

    public void setTotalBaggageWeightKg(BigDecimal totalBaggageWeightKg) {
        this.totalBaggageWeightKg = totalBaggageWeightKg;
    }

    public BigDecimal getEstimatedPassengerWeightKg() {
        return estimatedPassengerWeightKg;
    }

    public void setEstimatedPassengerWeightKg(BigDecimal estimatedPassengerWeightKg) {
        this.estimatedPassengerWeightKg = estimatedPassengerWeightKg;
    }

    public BigDecimal getTotalPayloadWeightKg() {
        return totalPayloadWeightKg;
    }

    public void setTotalPayloadWeightKg(BigDecimal totalPayloadWeightKg) {
        this.totalPayloadWeightKg = totalPayloadWeightKg;
    }

    public BigDecimal getMaxCargoCapacityKg() {
        return maxCargoCapacityKg;
    }

    public void setMaxCargoCapacityKg(BigDecimal maxCargoCapacityKg) {
        this.maxCargoCapacityKg = maxCargoCapacityKg;
    }

    public BigDecimal getMaxTakeoffWeightKg() {
        return maxTakeoffWeightKg;
    }

    public void setMaxTakeoffWeightKg(BigDecimal maxTakeoffWeightKg) {
        this.maxTakeoffWeightKg = maxTakeoffWeightKg;
    }

    public BigDecimal getCenterOfGravityMacPercent() {
        return centerOfGravityMacPercent;
    }

    public void setCenterOfGravityMacPercent(BigDecimal centerOfGravityMacPercent) {
        this.centerOfGravityMacPercent = centerOfGravityMacPercent;
    }

    public String getBalanceStatus() {
        return balanceStatus;
    }

    public void setBalanceStatus(String balanceStatus) {
        this.balanceStatus = balanceStatus;
    }

    public boolean isFlightCleared() {
        return flightCleared;
    }

    public void setFlightCleared(boolean flightCleared) {
        this.flightCleared = flightCleared;
    }
}
