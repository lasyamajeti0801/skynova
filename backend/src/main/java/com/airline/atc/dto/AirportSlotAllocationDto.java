package com.airline.atc.dto;

import com.airline.atc.enums.SlotMovementType;

import java.time.LocalTime;

public class AirportSlotAllocationDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private Long airlineId;
    private String airlineCode;
    private String airlineName;
    private LocalTime slotTime;
    private SlotMovementType movementType;
    private String season;
    private boolean historicalPrecedence;
    private String status;

    public AirportSlotAllocationDto() {
    }

    public AirportSlotAllocationDto(Long id, Long airportId, String airportIata,
                                    Long airlineId, String airlineCode, String airlineName,
                                    LocalTime slotTime, SlotMovementType movementType,
                                    String season, boolean historicalPrecedence, String status) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.airlineId = airlineId;
        this.airlineCode = airlineCode;
        this.airlineName = airlineName;
        this.slotTime = slotTime;
        this.movementType = movementType;
        this.season = season;
        this.historicalPrecedence = historicalPrecedence;
        this.status = status;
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

    public Long getAirlineId() {
        return airlineId;
    }

    public void setAirlineId(Long airlineId) {
        this.airlineId = airlineId;
    }

    public String getAirlineCode() {
        return airlineCode;
    }

    public void setAirlineCode(String airlineCode) {
        this.airlineCode = airlineCode;
    }

    public String getAirlineName() {
        return airlineName;
    }

    public void setAirlineName(String airlineName) {
        this.airlineName = airlineName;
    }

    public LocalTime getSlotTime() {
        return slotTime;
    }

    public void setSlotTime(LocalTime slotTime) {
        this.slotTime = slotTime;
    }

    public SlotMovementType getMovementType() {
        return movementType;
    }

    public void setMovementType(SlotMovementType movementType) {
        this.movementType = movementType;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public boolean isHistoricalPrecedence() {
        return historicalPrecedence;
    }

    public void setHistoricalPrecedence(boolean historicalPrecedence) {
        this.historicalPrecedence = historicalPrecedence;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
