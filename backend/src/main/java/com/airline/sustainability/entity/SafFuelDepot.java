package com.airline.sustainability.entity;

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
@Table(name = "saf_fuel_depots")
public class SafFuelDepot extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "depot_name", nullable = false, length = 100)
    private String depotName;

    @Column(name = "saf_blend_ratio_percent", nullable = false)
    private int safBlendRatioPercent = 35;

    @Column(name = "current_volume_liters", nullable = false, precision = 12, scale = 2)
    private BigDecimal currentVolumeLiters = new BigDecimal("250000.00");

    @Column(name = "capacity_liters", nullable = false, precision = 12, scale = 2)
    private BigDecimal capacityLiters = new BigDecimal("500000.00");

    @Column(name = "price_premium_per_liter", nullable = false, precision = 6, scale = 3)
    private BigDecimal pricePremiumPerLiter = new BigDecimal("0.450");

    public SafFuelDepot() {
    }

    public SafFuelDepot(Airport airport, String depotName, int safBlendRatioPercent,
                        BigDecimal currentVolumeLiters, BigDecimal capacityLiters,
                        BigDecimal pricePremiumPerLiter) {
        this.airport = airport;
        this.depotName = depotName;
        this.safBlendRatioPercent = safBlendRatioPercent;
        this.currentVolumeLiters = currentVolumeLiters;
        this.capacityLiters = capacityLiters;
        this.pricePremiumPerLiter = pricePremiumPerLiter;
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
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
}
