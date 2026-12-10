package com.airline.checkin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CheckInRequest {

    @NotBlank(message = "PNR is required")
    private String pnr;

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotNull(message = "Passenger ID is required")
    private Long passengerId;

    private Long seatId;
    private int baggageCount = 0;
    private BigDecimal baggageWeightKg = BigDecimal.ZERO;

    public CheckInRequest() {
    }

    public CheckInRequest(String pnr, Long flightId, Long passengerId, Long seatId,
                          int baggageCount, BigDecimal baggageWeightKg) {
        this.pnr = pnr;
        this.flightId = flightId;
        this.passengerId = passengerId;
        this.seatId = seatId;
        this.baggageCount = baggageCount;
        this.baggageWeightKg = baggageWeightKg != null ? baggageWeightKg : BigDecimal.ZERO;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public Long getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(Long passengerId) {
        this.passengerId = passengerId;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public int getBaggageCount() {
        return baggageCount;
    }

    public void setBaggageCount(int baggageCount) {
        this.baggageCount = baggageCount;
    }

    public BigDecimal getBaggageWeightKg() {
        return baggageWeightKg;
    }

    public void setBaggageWeightKg(BigDecimal baggageWeightKg) {
        this.baggageWeightKg = baggageWeightKg;
    }
}
