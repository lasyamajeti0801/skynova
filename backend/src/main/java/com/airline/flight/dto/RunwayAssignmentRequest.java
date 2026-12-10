package com.airline.flight.dto;

import jakarta.validation.constraints.NotNull;

public class RunwayAssignmentRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    private Long departureRunwayId;
    private Long arrivalRunwayId;

    public RunwayAssignmentRequest() {
    }

    public RunwayAssignmentRequest(Long flightId, Long departureRunwayId, Long arrivalRunwayId) {
        this.flightId = flightId;
        this.departureRunwayId = departureRunwayId;
        this.arrivalRunwayId = arrivalRunwayId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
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
}
