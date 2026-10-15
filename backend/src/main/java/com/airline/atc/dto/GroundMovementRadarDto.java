package com.airline.atc.dto;

import java.util.List;

public class GroundMovementRadarDto {

    private Long airportId;
    private String airportIata;
    private String airportName;
    private List<AirportTaxiwayNodeDto> surfaceNodes;
    private List<ApronMovementClearanceDto> activeClearances;
    private int aircraftOnGroundCount;
    private int taxiingOutCount;
    private int taxiingInCount;
    private int holdingShortCount;

    public GroundMovementRadarDto() {
    }

    public GroundMovementRadarDto(Long airportId, String airportIata, String airportName,
                                 List<AirportTaxiwayNodeDto> surfaceNodes,
                                 List<ApronMovementClearanceDto> activeClearances,
                                 int aircraftOnGroundCount, int taxiingOutCount,
                                 int taxiingInCount, int holdingShortCount) {
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.airportName = airportName;
        this.surfaceNodes = surfaceNodes;
        this.activeClearances = activeClearances;
        this.aircraftOnGroundCount = aircraftOnGroundCount;
        this.taxiingOutCount = taxiingOutCount;
        this.taxiingInCount = taxiingInCount;
        this.holdingShortCount = holdingShortCount;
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

    public String getAirportName() {
        return airportName;
    }

    public void setAirportName(String airportName) {
        this.airportName = airportName;
    }

    public List<AirportTaxiwayNodeDto> getSurfaceNodes() {
        return surfaceNodes;
    }

    public void setSurfaceNodes(List<AirportTaxiwayNodeDto> surfaceNodes) {
        this.surfaceNodes = surfaceNodes;
    }

    public List<ApronMovementClearanceDto> getActiveClearances() {
        return activeClearances;
    }

    public void setActiveClearances(List<ApronMovementClearanceDto> activeClearances) {
        this.activeClearances = activeClearances;
    }

    public int getAircraftOnGroundCount() {
        return aircraftOnGroundCount;
    }

    public void setAircraftOnGroundCount(int aircraftOnGroundCount) {
        this.aircraftOnGroundCount = aircraftOnGroundCount;
    }

    public int getTaxiingOutCount() {
        return taxiingOutCount;
    }

    public void setTaxiingOutCount(int taxiingOutCount) {
        this.taxiingOutCount = taxiingOutCount;
    }

    public int getTaxiingInCount() {
        return taxiingInCount;
    }

    public void setTaxiingInCount(int taxiingInCount) {
        this.taxiingInCount = taxiingInCount;
    }

    public int getHoldingShortCount() {
        return holdingShortCount;
    }

    public void setHoldingShortCount(int holdingShortCount) {
        this.holdingShortCount = holdingShortCount;
    }
}
