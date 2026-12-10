package com.airline.retail.entity;

import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import com.airline.retail.enums.StoreCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "concession_stores")
public class ConcessionStore extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "store_name", nullable = false, length = 100)
    private String storeName;

    @Enumerated(EnumType.STRING)
    @Column(name = "store_category", nullable = false, length = 30)
    private StoreCategory storeCategory;

    @Column(name = "terminal", nullable = false, length = 20)
    private String terminal;

    @Column(name = "location_gate_ref", nullable = false, length = 50)
    private String locationGateRef;

    @Column(name = "opening_hours", nullable = false, length = 50)
    private String openingHours = "05:00 - 23:00";

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public ConcessionStore() {
    }

    public ConcessionStore(Airport airport, String storeName, StoreCategory storeCategory,
                           String terminal, String locationGateRef, String openingHours,
                           boolean isActive) {
        this.airport = airport;
        this.storeName = storeName;
        this.storeCategory = storeCategory;
        this.terminal = terminal;
        this.locationGateRef = locationGateRef;
        this.openingHours = openingHours != null ? openingHours : "05:00 - 23:00";
        this.isActive = isActive;
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public StoreCategory getStoreCategory() {
        return storeCategory;
    }

    public void setStoreCategory(StoreCategory storeCategory) {
        this.storeCategory = storeCategory;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public String getLocationGateRef() {
        return locationGateRef;
    }

    public void setLocationGateRef(String locationGateRef) {
        this.locationGateRef = locationGateRef;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
