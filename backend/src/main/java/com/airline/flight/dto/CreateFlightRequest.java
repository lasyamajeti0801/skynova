package com.airline.flight.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.Instant;

public class CreateFlightRequest {

    @NotBlank(message = "Flight number is required")
    @Pattern(regexp = "^[A-Z0-9]{2,3}\\d{1,4}$", message = "Flight number must follow standard IATA format (e.g. SF101, AG205)")
    private String flightNumber;

    @NotNull(message = "Airline ID is required")
    private Long airlineId;

    @NotNull(message = "Route ID is required")
    private Long routeId;

    @NotNull(message = "Aircraft ID is required")
    private Long aircraftId;

    private Long departureGateId;
    private Long arrivalGateId;
    private Long departureRunwayId;
    private Long arrivalRunwayId;

    @NotNull(message = "Scheduled departure time is required")
    @Future(message = "Scheduled departure time must be in the future")
    private Instant scheduledDepartureTime;

    @NotNull(message = "Scheduled arrival time is required")
    @Future(message = "Scheduled arrival time must be in the future")
    private Instant scheduledArrivalTime;

    @NotNull(message = "Base fare is required")
    @DecimalMin(value = "10.00", message = "Base fare must be at least $10.00")
    private BigDecimal baseFare;

    public CreateFlightRequest() {
    }

    public CreateFlightRequest(String flightNumber, Long airlineId, Long routeId, Long aircraftId,
                               Instant scheduledDepartureTime, Instant scheduledArrivalTime, BigDecimal baseFare) {
        this.flightNumber = flightNumber;
        this.airlineId = airlineId;
        this.routeId = routeId;
        this.aircraftId = aircraftId;
        this.scheduledDepartureTime = scheduledDepartureTime;
        this.scheduledArrivalTime = scheduledArrivalTime;
        this.baseFare = baseFare;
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

    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
    }

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
    }

    public Long getDepartureGateId() {
        return departureGateId;
    }

    public void setDepartureGateId(Long departureGateId) {
        this.departureGateId = departureGateId;
    }

    public Long getArrivalGateId() {
        return arrivalGateId;
    }

    public void setArrivalGateId(Long arrivalGateId) {
        this.arrivalGateId = arrivalGateId;
    }

    public Long getDepartureRunwayId() {
        return departureRunwayId;
    }

    public void setDepartureRunwayId(Long departureRunwayId) {
        this.departureRunwayId = departureRunwayId;
    }

    public Long getArrivalRunwayId() {
        return arrivalRunwayId;
    }

    public void setArrivalRunwayId(Long arrivalRunwayId) {
        this.arrivalRunwayId = arrivalRunwayId;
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

    public BigDecimal getBaseFare() {
        return baseFare;
    }

    public void setBaseFare(BigDecimal baseFare) {
        this.baseFare = baseFare;
    }
}
