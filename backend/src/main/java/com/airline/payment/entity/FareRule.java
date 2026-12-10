package com.airline.payment.entity;

import com.airline.aircraft.enums.CabinClass;
import com.airline.airline.entity.Airline;
import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Route;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "fare_rules")
public class FareRule extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airline_id", nullable = false)
    private Airline airline;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id")
    private Route route;

    @Enumerated(EnumType.STRING)
    @Column(name = "cabin_class", nullable = false, length = 20)
    private CabinClass cabinClass = CabinClass.ECONOMY;

    @Column(name = "base_rate_per_km", nullable = false, precision = 10, scale = 4)
    private BigDecimal baseRatePerKm;

    @Column(name = "fuel_surcharge_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal fuelSurchargePercent = new BigDecimal("12.50");

    @Column(name = "airport_tax", nullable = false, precision = 10, scale = 2)
    private BigDecimal airportTax = new BigDecimal("35.00");

    @Column(name = "vat_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal vatPercent = new BigDecimal("18.00");

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public FareRule() {
    }

    public FareRule(Airline airline, Route route, CabinClass cabinClass, BigDecimal baseRatePerKm,
                    BigDecimal fuelSurchargePercent, BigDecimal airportTax, BigDecimal vatPercent) {
        this.airline = airline;
        this.route = route;
        this.cabinClass = cabinClass != null ? cabinClass : CabinClass.ECONOMY;
        this.baseRatePerKm = baseRatePerKm;
        this.fuelSurchargePercent = fuelSurchargePercent != null ? fuelSurchargePercent : new BigDecimal("12.50");
        this.airportTax = airportTax != null ? airportTax : new BigDecimal("35.00");
        this.vatPercent = vatPercent != null ? vatPercent : new BigDecimal("18.00");
        this.active = true;
    }

    public Airline getAirline() {
        return airline;
    }

    public void setAirline(Airline airline) {
        this.airline = airline;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public CabinClass getCabinClass() {
        return cabinClass;
    }

    public void setCabinClass(CabinClass cabinClass) {
        this.cabinClass = cabinClass;
    }

    public BigDecimal getBaseRatePerKm() {
        return baseRatePerKm;
    }

    public void setBaseRatePerKm(BigDecimal baseRatePerKm) {
        this.baseRatePerKm = baseRatePerKm;
    }

    public BigDecimal getFuelSurchargePercent() {
        return fuelSurchargePercent;
    }

    public void setFuelSurchargePercent(BigDecimal fuelSurchargePercent) {
        this.fuelSurchargePercent = fuelSurchargePercent;
    }

    public BigDecimal getAirportTax() {
        return airportTax;
    }

    public void setAirportTax(BigDecimal airportTax) {
        this.airportTax = airportTax;
    }

    public BigDecimal getVatPercent() {
        return vatPercent;
    }

    public void setVatPercent(BigDecimal vatPercent) {
        this.vatPercent = vatPercent;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
