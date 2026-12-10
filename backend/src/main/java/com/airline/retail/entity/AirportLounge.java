package com.airline.retail.entity;

import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import com.airline.retail.enums.LoungeTierAccess;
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
@Table(name = "airport_lounges")
public class AirportLounge extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "lounge_name", nullable = false, length = 100)
    private String loungeName;

    @Column(name = "terminal", nullable = false, length = 20)
    private String terminal;

    @Enumerated(EnumType.STRING)
    @Column(name = "tier_access_level", nullable = false, length = 30)
    private LoungeTierAccess tierAccessLevel;

    @Column(name = "capacity", nullable = false)
    private int capacity = 120;

    @Column(name = "walkin_day_pass_price", precision = 10, scale = 2)
    private BigDecimal walkinDayPassPrice = new BigDecimal("75.00");

    @Column(name = "has_showers")
    private boolean hasShowers = true;

    @Column(name = "has_nap_pods")
    private boolean hasNapPods = true;

    @Column(name = "has_private_suites")
    private boolean hasPrivateSuites = false;

    @Column(name = "is_open_24h")
    private boolean isOpen24h = true;

    public AirportLounge() {
    }

    public AirportLounge(Airport airport, String loungeName, String terminal,
                         LoungeTierAccess tierAccessLevel, int capacity,
                         BigDecimal walkinDayPassPrice, boolean hasShowers,
                         boolean hasNapPods, boolean hasPrivateSuites, boolean isOpen24h) {
        this.airport = airport;
        this.loungeName = loungeName;
        this.terminal = terminal;
        this.tierAccessLevel = tierAccessLevel;
        this.capacity = capacity;
        this.walkinDayPassPrice = walkinDayPassPrice != null ? walkinDayPassPrice : new BigDecimal("75.00");
        this.hasShowers = hasShowers;
        this.hasNapPods = hasNapPods;
        this.hasPrivateSuites = hasPrivateSuites;
        this.isOpen24h = isOpen24h;
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
    }

    public String getLoungeName() {
        return loungeName;
    }

    public void setLoungeName(String loungeName) {
        this.loungeName = loungeName;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public LoungeTierAccess getTierAccessLevel() {
        return tierAccessLevel;
    }

    public void setTierAccessLevel(LoungeTierAccess tierAccessLevel) {
        this.tierAccessLevel = tierAccessLevel;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getWalkinDayPassPrice() {
        return walkinDayPassPrice;
    }

    public void setWalkinDayPassPrice(BigDecimal walkinDayPassPrice) {
        this.walkinDayPassPrice = walkinDayPassPrice;
    }

    public boolean isHasShowers() {
        return hasShowers;
    }

    public void setHasShowers(boolean hasShowers) {
        this.hasShowers = hasShowers;
    }

    public boolean isHasNapPods() {
        return hasNapPods;
    }

    public void setHasNapPods(boolean hasNapPods) {
        this.hasNapPods = hasNapPods;
    }

    public boolean isHasPrivateSuites() {
        return hasPrivateSuites;
    }

    public void setHasPrivateSuites(boolean hasPrivateSuites) {
        this.hasPrivateSuites = hasPrivateSuites;
    }

    public boolean isOpen24h() {
        return isOpen24h;
    }

    public void setOpen24h(boolean open24h) {
        isOpen24h = open24h;
    }
}
