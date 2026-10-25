package com.airline.charter.dto;

import java.math.BigDecimal;

public class CharterAircraftDto {

    private Long id;
    private String tailNumber;
    private String aircraftModel;
    private int cabinSeatingCapacity;
    private BigDecimal hourlyCharterRate;
    private int rangeNauticalMiles;
    private Long homeBaseAirportId;
    private String homeBaseIata;
    private boolean isAvailable;

    public CharterAircraftDto() {
    }

    public CharterAircraftDto(Long id, String tailNumber, String aircraftModel,
                              int cabinSeatingCapacity, BigDecimal hourlyCharterRate,
                              int rangeNauticalMiles, Long homeBaseAirportId,
                              String homeBaseIata, boolean isAvailable) {
        this.id = id;
        this.tailNumber = tailNumber;
        this.aircraftModel = aircraftModel;
        this.cabinSeatingCapacity = cabinSeatingCapacity;
        this.hourlyCharterRate = hourlyCharterRate;
        this.rangeNauticalMiles = rangeNauticalMiles;
        this.homeBaseAirportId = homeBaseAirportId;
        this.homeBaseIata = homeBaseIata;
        this.isAvailable = isAvailable;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTailNumber() {
        return tailNumber;
    }

    public void setTailNumber(String tailNumber) {
        this.tailNumber = tailNumber;
    }

    public String getAircraftModel() {
        return aircraftModel;
    }

    public void setAircraftModel(String aircraftModel) {
        this.aircraftModel = aircraftModel;
    }

    public int getCabinSeatingCapacity() {
        return cabinSeatingCapacity;
    }

    public void setCabinSeatingCapacity(int cabinSeatingCapacity) {
        this.cabinSeatingCapacity = cabinSeatingCapacity;
    }

    public BigDecimal getHourlyCharterRate() {
        return hourlyCharterRate;
    }

    public void setHourlyCharterRate(BigDecimal hourlyCharterRate) {
        this.hourlyCharterRate = hourlyCharterRate;
    }

    public int getRangeNauticalMiles() {
        return rangeNauticalMiles;
    }

    public void setRangeNauticalMiles(int rangeNauticalMiles) {
        this.rangeNauticalMiles = rangeNauticalMiles;
    }

    public Long getHomeBaseAirportId() {
        return homeBaseAirportId;
    }

    public void setHomeBaseAirportId(Long homeBaseAirportId) {
        this.homeBaseAirportId = homeBaseAirportId;
    }

    public String getHomeBaseIata() {
        return homeBaseIata;
    }

    public void setHomeBaseIata(String homeBaseIata) {
        this.homeBaseIata = homeBaseIata;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
