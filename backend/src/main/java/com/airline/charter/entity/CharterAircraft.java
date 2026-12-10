package com.airline.charter.entity;

import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "charter_aircraft")
public class CharterAircraft extends BaseEntity {

    @Column(name = "tail_number", nullable = false, unique = true, length = 15)
    private String tailNumber;

    @Column(name = "aircraft_model", nullable = false, length = 50)
    private String aircraftModel;

    @Column(name = "cabin_seating_capacity", nullable = false)
    private int cabinSeatingCapacity = 14;

    @Column(name = "hourly_charter_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal hourlyCharterRate = new BigDecimal("9500.00");

    @Column(name = "range_nautical_miles", nullable = false)
    private int rangeNauticalMiles = 7500;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "home_base_airport_id", nullable = false)
    private Airport homeBaseAirport;

    @Column(name = "is_available", nullable = false)
    private boolean isAvailable = true;

    public CharterAircraft() {
    }

    public CharterAircraft(String tailNumber, String aircraftModel, int cabinSeatingCapacity,
                           BigDecimal hourlyCharterRate, int rangeNauticalMiles,
                           Airport homeBaseAirport, boolean isAvailable) {
        this.tailNumber = tailNumber;
        this.aircraftModel = aircraftModel;
        this.cabinSeatingCapacity = cabinSeatingCapacity;
        this.hourlyCharterRate = hourlyCharterRate;
        this.rangeNauticalMiles = rangeNauticalMiles;
        this.homeBaseAirport = homeBaseAirport;
        this.isAvailable = isAvailable;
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

    public Airport getHomeBaseAirport() {
        return homeBaseAirport;
    }

    public void setHomeBaseAirport(Airport homeBaseAirport) {
        this.homeBaseAirport = homeBaseAirport;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
