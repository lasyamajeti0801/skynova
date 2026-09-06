package com.airline.airline.dto;

public class AirlineBranchDto {

    private Long id;
    private Long airlineId;
    private String airlineName;
    private Long airportId;
    private String airportIata;
    private String airportName;
    private String contactPhone;
    private String contactEmail;
    private String stationManager;

    public AirlineBranchDto() {
    }

    public AirlineBranchDto(Long id, Long airlineId, String airlineName, Long airportId,
                            String airportIata, String airportName, String contactPhone,
                            String contactEmail, String stationManager) {
        this.id = id;
        this.airlineId = airlineId;
        this.airlineName = airlineName;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.airportName = airportName;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.stationManager = stationManager;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAirlineId() {
        return airlineId;
    }

    public void setAirlineId(Long airlineId) {
        this.airlineId = airlineId;
    }

    public String getAirlineName() {
        return airlineName;
    }

    public void setAirlineName(String airlineName) {
        this.airlineName = airlineName;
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

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getStationManager() {
        return stationManager;
    }

    public void setStationManager(String stationManager) {
        this.stationManager = stationManager;
    }
}
