package com.airline.airport.dto;

import com.airline.airport.enums.GateStatus;

public class GateDto {

    private Long id;
    private Long terminalId;
    private String terminalName;
    private Long airportId;
    private String airportIata;
    private String gateNumber;
    private GateStatus status;

    public GateDto() {
    }

    public GateDto(Long id, Long terminalId, String terminalName, Long airportId,
                   String airportIata, String gateNumber, GateStatus status) {
        this.id = id;
        this.terminalId = terminalId;
        this.terminalName = terminalName;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.gateNumber = gateNumber;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTerminalId() {
        return terminalId;
    }

    public void setTerminalId(Long terminalId) {
        this.terminalId = terminalId;
    }

    public String getTerminalName() {
        return terminalName;
    }

    public void setTerminalName(String terminalName) {
        this.terminalName = terminalName;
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

    public String getGateNumber() {
        return gateNumber;
    }

    public void setGateNumber(String gateNumber) {
        this.gateNumber = gateNumber;
    }

    public GateStatus getStatus() {
        return status;
    }

    public void setStatus(GateStatus status) {
        this.status = status;
    }
}
