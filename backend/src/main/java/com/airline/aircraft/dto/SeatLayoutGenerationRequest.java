package com.airline.aircraft.dto;

import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.enums.SeatType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class SeatLayoutGenerationRequest {

    @NotNull(message = "Aircraft ID is required")
    private Long aircraftId;

    @Min(value = 0, message = "First class rows cannot be negative")
    private int firstClassRows;

    @Min(value = 0, message = "Business rows cannot be negative")
    private int businessRows;

    @Min(value = 0, message = "Premium economy rows cannot be negative")
    private int premiumEconomyRows;

    @Min(value = 1, message = "Economy rows must be at least 1")
    private int economyRows;

    public SeatLayoutGenerationRequest() {
    }

    public SeatLayoutGenerationRequest(Long aircraftId, int firstClassRows, int businessRows,
                                       int premiumEconomyRows, int economyRows) {
        this.aircraftId = aircraftId;
        this.firstClassRows = firstClassRows;
        this.businessRows = businessRows;
        this.premiumEconomyRows = premiumEconomyRows;
        this.economyRows = economyRows;
    }

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
    }

    public int getFirstClassRows() {
        return firstClassRows;
    }

    public void setFirstClassRows(int firstClassRows) {
        this.firstClassRows = firstClassRows;
    }

    public int getBusinessRows() {
        return businessRows;
    }

    public void setBusinessRows(int businessRows) {
        this.businessRows = businessRows;
    }

    public int getPremiumEconomyRows() {
        return premiumEconomyRows;
    }

    public void setPremiumEconomyRows(int premiumEconomyRows) {
        this.premiumEconomyRows = premiumEconomyRows;
    }

    public int getEconomyRows() {
        return economyRows;
    }

    public void setEconomyRows(int economyRows) {
        this.economyRows = economyRows;
    }
}
