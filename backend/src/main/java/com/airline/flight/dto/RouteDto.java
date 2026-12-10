package com.airline.flight.dto;

import com.airline.flight.enums.RouteStatus;

public class RouteDto {

    private Long id;
    private Long airlineId;
    private String airlineName;
    private String airlineIata;
    private Long originAirportId;
    private String originIata;
    private String originCity;
    private Long destinationAirportId;
    private String destinationIata;
    private String destinationCity;
    private Integer distanceKm;
    private Integer estimatedDurationMinutes;
    private RouteStatus status;

    public RouteDto() {
    }

    public RouteDto(Long id, Long airlineId, String airlineName, String airlineIata,
                    Long originAirportId, String originIata, String originCity,
                    Long destinationAirportId, String destinationIata, String destinationCity,
                    Integer distanceKm, Integer estimatedDurationMinutes, RouteStatus status) {
        this.id = id;
        this.airlineId = airlineId;
        this.airlineName = airlineName;
        this.airlineIata = airlineIata;
        this.originAirportId = originAirportId;
        this.originIata = originIata;
        this.originCity = originCity;
        this.destinationAirportId = destinationAirportId;
        this.destinationIata = destinationIata;
        this.destinationCity = destinationCity;
        this.distanceKm = distanceKm;
        this.estimatedDurationMinutes = estimatedDurationMinutes;
        this.status = status;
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

    public String getAirlineIata() {
        return airlineIata;
    }

    public void setAirlineIata(String airlineIata) {
        this.airlineIata = airlineIata;
    }

    public Long getOriginAirportId() {
        return originAirportId;
    }

    public void setOriginAirportId(Long originAirportId) {
        this.originAirportId = originAirportId;
    }

    public String getOriginIata() {
        return originIata;
    }

    public void setOriginIata(String originIata) {
        this.originIata = originIata;
    }

    public String getOriginCity() {
        return originCity;
    }

    public void setOriginCity(String originCity) {
        this.originCity = originCity;
    }

    public Long getDestinationAirportId() {
        return destinationAirportId;
    }

    public void setDestinationAirportId(Long destinationAirportId) {
        this.destinationAirportId = destinationAirportId;
    }

    public String getDestinationIata() {
        return destinationIata;
    }

    public void setDestinationIata(String destinationIata) {
        this.destinationIata = destinationIata;
    }

    public String getDestinationCity() {
        return destinationCity;
    }

    public void setDestinationCity(String destinationCity) {
        this.destinationCity = destinationCity;
    }

    public Integer getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Integer distanceKm) {
        this.distanceKm = distanceKm;
    }

    public Integer getEstimatedDurationMinutes() {
        return estimatedDurationMinutes;
    }

    public void setEstimatedDurationMinutes(Integer estimatedDurationMinutes) {
        this.estimatedDurationMinutes = estimatedDurationMinutes;
    }

    public RouteStatus getStatus() {
        return status;
    }

    public void setStatus(RouteStatus status) {
        this.status = status;
    }
}
