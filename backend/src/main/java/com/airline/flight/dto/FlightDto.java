package com.airline.flight.dto;

import com.airline.flight.enums.DelayReason;
import com.airline.flight.enums.FlightStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class FlightDto {

    private Long id;
    private String flightNumber;
    private Long airlineId;
    private String airlineName;
    private String airlineIata;
    private Long routeId;
    private String originIata;
    private String originCity;
    private String destinationIata;
    private String destinationCity;
    private Long aircraftId;
    private String aircraftRegistration;
    private String aircraftModel;
    private Long departureGateId;
    private String departureGateNumber;
    private Long arrivalGateId;
    private String arrivalGateNumber;
    private Long departureRunwayId;
    private String departureRunwayIdentifier;
    private Long arrivalRunwayId;
    private String arrivalRunwayIdentifier;
    private Instant scheduledDepartureTime;
    private Instant scheduledArrivalTime;
    private Instant actualDepartureTime;
    private Instant actualArrivalTime;
    private FlightStatus status;
    private int delayMinutes;
    private DelayReason delayReason;
    private String cancellationReason;
    private BigDecimal baseFare;
    private int economySeatsAvailable;
    private int businessSeatsAvailable;
    private int firstClassSeatsAvailable;
    private int totalSeatsAvailable;

    public FlightDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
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

    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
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

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
    }

    public String getAircraftRegistration() {
        return aircraftRegistration;
    }

    public void setAircraftRegistration(String aircraftRegistration) {
        this.aircraftRegistration = aircraftRegistration;
    }

    public String getAircraftModel() {
        return aircraftModel;
    }

    public void setAircraftModel(String aircraftModel) {
        this.aircraftModel = aircraftModel;
    }

    public Long getDepartureGateId() {
        return departureGateId;
    }

    public void setDepartureGateId(Long departureGateId) {
        this.departureGateId = departureGateId;
    }

    public String getDepartureGateNumber() {
        return departureGateNumber;
    }

    public void setDepartureGateNumber(String departureGateNumber) {
        this.departureGateNumber = departureGateNumber;
    }

    public Long getArrivalGateId() {
        return arrivalGateId;
    }

    public void setArrivalGateId(Long arrivalGateId) {
        this.arrivalGateId = arrivalGateId;
    }

    public String getArrivalGateNumber() {
        return arrivalGateNumber;
    }

    public void setArrivalGateNumber(String arrivalGateNumber) {
        this.arrivalGateNumber = arrivalGateNumber;
    }

    public Long getDepartureRunwayId() {
        return departureRunwayId;
    }

    public void setDepartureRunwayId(Long departureRunwayId) {
        this.departureRunwayId = departureRunwayId;
    }

    public String getDepartureRunwayIdentifier() {
        return departureRunwayIdentifier;
    }

    public void setDepartureRunwayIdentifier(String departureRunwayIdentifier) {
        this.departureRunwayIdentifier = departureRunwayIdentifier;
    }

    public Long getArrivalRunwayId() {
        return arrivalRunwayId;
    }

    public void setArrivalRunwayId(Long arrivalRunwayId) {
        this.arrivalRunwayId = arrivalRunwayId;
    }

    public String getArrivalRunwayIdentifier() {
        return arrivalRunwayIdentifier;
    }

    public void setArrivalRunwayIdentifier(String arrivalRunwayIdentifier) {
        this.arrivalRunwayIdentifier = arrivalRunwayIdentifier;
    }

    public Instant getScheduledDepartureTime() {
        return scheduledDepartureTime;
    }

    public void setScheduledDepartureTime(Instant scheduledDepartureTime) {
        this.scheduledDepartureTime = scheduledDepartureTime;
    }

    public Instant getScheduledArrivalTime() {
        return scheduledArrivalTime;
    }

    public void setScheduledArrivalTime(Instant scheduledArrivalTime) {
        this.scheduledArrivalTime = scheduledArrivalTime;
    }

    public Instant getActualDepartureTime() {
        return actualDepartureTime;
    }

    public void setActualDepartureTime(Instant actualDepartureTime) {
        this.actualDepartureTime = actualDepartureTime;
    }

    public Instant getActualArrivalTime() {
        return actualArrivalTime;
    }

    public void setActualArrivalTime(Instant actualArrivalTime) {
        this.actualArrivalTime = actualArrivalTime;
    }

    public FlightStatus getStatus() {
        return status;
    }

    public void setStatus(FlightStatus status) {
        this.status = status;
    }

    public int getDelayMinutes() {
        return delayMinutes;
    }

    public void setDelayMinutes(int delayMinutes) {
        this.delayMinutes = delayMinutes;
    }

    public DelayReason getDelayReason() {
        return delayReason;
    }

    public void setDelayReason(DelayReason delayReason) {
        this.delayReason = delayReason;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public BigDecimal getBaseFare() {
        return baseFare;
    }

    public void setBaseFare(BigDecimal baseFare) {
        this.baseFare = baseFare;
    }

    public int getEconomySeatsAvailable() {
        return economySeatsAvailable;
    }

    public void setEconomySeatsAvailable(int economySeatsAvailable) {
        this.economySeatsAvailable = economySeatsAvailable;
    }

    public int getBusinessSeatsAvailable() {
        return businessSeatsAvailable;
    }

    public void setBusinessSeatsAvailable(int businessSeatsAvailable) {
        this.businessSeatsAvailable = businessSeatsAvailable;
    }

    public int getFirstClassSeatsAvailable() {
        return firstClassSeatsAvailable;
    }

    public void setFirstClassSeatsAvailable(int firstClassSeatsAvailable) {
        this.firstClassSeatsAvailable = firstClassSeatsAvailable;
    }

    public int getTotalSeatsAvailable() {
        return economySeatsAvailable + businessSeatsAvailable + firstClassSeatsAvailable;
    }
}
