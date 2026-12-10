package com.airline.airport.dto;

public class TerminalDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String name;
    private String description;
    private int gateCount;
    private int counterCount;

    public TerminalDto() {
    }

    public TerminalDto(Long id, Long airportId, String airportIata, String name,
                       String description, int gateCount, int counterCount) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.name = name;
        this.description = description;
        this.gateCount = gateCount;
        this.counterCount = counterCount;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getGateCount() {
        return gateCount;
    }

    public void setGateCount(int gateCount) {
        this.gateCount = gateCount;
    }

    public int getCounterCount() {
        return counterCount;
    }

    public void setCounterCount(int counterCount) {
        this.counterCount = counterCount;
    }
}
