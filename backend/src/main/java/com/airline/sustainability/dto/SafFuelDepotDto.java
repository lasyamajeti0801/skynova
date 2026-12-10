package com.airline.sustainability.dto;

import java.math.BigDecimal;

public class SafFuelDepotDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String depotName;
    private int safBlendRatioPercent;
    private BigDecimal currentVolumeLiters;
    private BigDecimal capacityLiters;
    private BigDecimal pricePremiumPerLiter;
    private int fillPercentage;

    public SafFuelDepotDto() {
    }

    public SafFuelDepotDto(Long id, Long airportId, String airportIata,
                           String depotName, int safBlendRatioPercent,
                           BigDecimal currentVolumeLiters, BigDecimal capacityLiters,
                           BigDecimal pricePremiumPerLiter, int fillPercentage) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.depotName = depotName;
        this.safBlendRatioPercent = safBlendRatioPercent;
        this.currentVolumeLiters = currentVolumeLiters;
        this.capacityLiters = capacityLiters;
        this.pricePremiumPerLiter = pricePremiumPerLiter;
        this.fillPercentage = fillPercentage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAirportId() {
        return airportId;
    }

    public void setAirportId(Long airportId) {
        this.airportId = airportId;
    }

    public String getAirportIata() {
        return airportIata;
    }

    public void setAirportIata(String airportIata) {
        this.airportIata = airportIata;
    }

    public String getDepotName() {
        return depotName;
    }

    public void setDepotName(String depotName) {
        this.depotName = depotName;
    }

    public int getSafBlendRatioPercent() {
        return safBlendRatioPercent;
    }

    public void setSafBlendRatioPercent(int safBlendRatioPercent) {
        this.safBlendRatioPercent = safBlendRatioPercent;
    }

    public BigDecimal getCurrentVolumeLiters() {
        return currentVolumeLiters;
    }

    public void setCurrentVolumeLiters(BigDecimal currentVolumeLiters) {
        this.currentVolumeLiters = currentVolumeLiters;
    }

    public BigDecimal getCapacityLiters() {
        return capacityLiters;
    }

    public void setCapacityLiters(BigDecimal capacityLiters) {
        this.capacityLiters = capacityLiters;
    }

    public BigDecimal getPricePremiumPerLiter() {
        return pricePremiumPerLiter;
    }

    public void setPricePremiumPerLiter(BigDecimal pricePremiumPerLiter) {
        this.pricePremiumPerLiter = pricePremiumPerLiter;
    }

    public int getFillPercentage() {
        return fillPercentage;
    }

    public void setFillPercentage(int fillPercentage) {
        this.fillPercentage = fillPercentage;
    }
}
