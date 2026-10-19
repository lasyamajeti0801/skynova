package com.airline.retail.dto;

import com.airline.retail.enums.StoreCategory;

public class ConcessionStoreDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String storeName;
    private StoreCategory storeCategory;
    private String terminal;
    private String locationGateRef;
    private String openingHours;
    private boolean isActive;

    public ConcessionStoreDto() {
    }

    public ConcessionStoreDto(Long id, Long airportId, String airportIata,
                              String storeName, StoreCategory storeCategory,
                              String terminal, String locationGateRef,
                              String openingHours, boolean isActive) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.storeName = storeName;
        this.storeCategory = storeCategory;
        this.terminal = terminal;
        this.locationGateRef = locationGateRef;
        this.openingHours = openingHours;
        this.isActive = isActive;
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
