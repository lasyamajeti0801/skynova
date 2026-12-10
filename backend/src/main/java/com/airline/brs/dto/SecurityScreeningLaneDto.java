package com.airline.brs.dto;

public class SecurityScreeningLaneDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String laneIdentifier;
    private String edsScannerModel;
    private int screeningThroughputBagsPerHour;
    private boolean isOperational;

    public SecurityScreeningLaneDto() {
    }

    public SecurityScreeningLaneDto(Long id, Long airportId, String airportIata,
                                   String laneIdentifier, String edsScannerModel,
                                   int screeningThroughputBagsPerHour, boolean isOperational) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.laneIdentifier = laneIdentifier;
        this.edsScannerModel = edsScannerModel;
        this.screeningThroughputBagsPerHour = screeningThroughputBagsPerHour;
        this.isOperational = isOperational;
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

    public String getLaneIdentifier() {
        return laneIdentifier;
    }

    public void setLaneIdentifier(String laneIdentifier) {
        this.laneIdentifier = laneIdentifier;
    }

    public String getEdsScannerModel() {
        return edsScannerModel;
    }

    public void setEdsScannerModel(String edsScannerModel) {
        this.edsScannerModel = edsScannerModel;
    }

    public int getScreeningThroughputBagsPerHour() {
        return screeningThroughputBagsPerHour;
    }

    public void setScreeningThroughputBagsPerHour(int screeningThroughputBagsPerHour) {
        this.screeningThroughputBagsPerHour = screeningThroughputBagsPerHour;
    }

    public boolean isOperational() {
        return isOperational;
    }

    public void setOperational(boolean operational) {
        isOperational = operational;
    }
}
