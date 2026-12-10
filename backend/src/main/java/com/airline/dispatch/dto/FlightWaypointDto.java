package com.airline.dispatch.dto;

import java.math.BigDecimal;

public class FlightWaypointDto {

    private Long id;
    private int sequenceOrder;
    private String waypointIdent;
    private String airway;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String flightLevel;
    private int windComponentKts;
    private int temperatureCelsius;

    public FlightWaypointDto() {
    }

    public FlightWaypointDto(Long id, int sequenceOrder, String waypointIdent,
                             String airway, BigDecimal latitude, BigDecimal longitude,
                             String flightLevel, int windComponentKts, int temperatureCelsius) {
        this.id = id;
        this.sequenceOrder = sequenceOrder;
        this.waypointIdent = waypointIdent;
        this.airway = airway;
        this.latitude = latitude;
        this.longitude = longitude;
        this.flightLevel = flightLevel;
        this.windComponentKts = windComponentKts;
        this.temperatureCelsius = temperatureCelsius;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getSequenceOrder() {
        return sequenceOrder;
    }

    public void setSequenceOrder(int sequenceOrder) {
        this.sequenceOrder = sequenceOrder;
    }

    public String getWaypointIdent() {
        return waypointIdent;
    }

    public void setWaypointIdent(String waypointIdent) {
        this.waypointIdent = waypointIdent;
    }

    public String getAirway() {
        return airway;
    }

    public void setAirway(String airway) {
        this.airway = airway;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public String getFlightLevel() {
        return flightLevel;
    }

    public void setFlightLevel(String flightLevel) {
        this.flightLevel = flightLevel;
    }

    public int getWindComponentKts() {
        return windComponentKts;
    }

    public void setWindComponentKts(int windComponentKts) {
        this.windComponentKts = windComponentKts;
    }

    public int getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(int temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }
}
