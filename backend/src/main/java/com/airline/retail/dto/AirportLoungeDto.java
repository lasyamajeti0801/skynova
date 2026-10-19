package com.airline.retail.dto;

import com.airline.retail.enums.LoungeTierAccess;

import java.math.BigDecimal;

public class AirportLoungeDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String loungeName;
    private String terminal;
    private LoungeTierAccess tierAccessLevel;
    private String tierAccessLevelDescription;
    private int capacity;
    private BigDecimal walkinDayPassPrice;
    private boolean hasShowers;
    private boolean hasNapPods;
    private boolean hasPrivateSuites;
    private boolean isOpen24h;

    public AirportLoungeDto() {
    }

    public AirportLoungeDto(Long id, Long airportId, String airportIata,
                            String loungeName, String terminal, LoungeTierAccess tierAccessLevel,
                            String tierAccessLevelDescription, int capacity,
                            BigDecimal walkinDayPassPrice, boolean hasShowers,
                            boolean hasNapPods, boolean hasPrivateSuites, boolean isOpen24h) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.loungeName = loungeName;
        this.terminal = terminal;
        this.tierAccessLevel = tierAccessLevel;
        this.tierAccessLevelDescription = tierAccessLevelDescription;
        this.capacity = capacity;
        this.walkinDayPassPrice = walkinDayPassPrice;
        this.hasShowers = hasShowers;
        this.hasNapPods = hasNapPods;
        this.hasPrivateSuites = hasPrivateSuites;
        this.isOpen24h = isOpen24h;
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

    public String getTierAccessLevelDescription() {
        return tierAccessLevelDescription;
    }

    public void setTierAccessLevelDescription(String tierAccessLevelDescription) {
        this.tierAccessLevelDescription = tierAccessLevelDescription;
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
