package com.airline.flight.dto;

import jakarta.validation.constraints.NotNull;

public class GateAssignmentRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    private Long departureGateId;
    private Long arrivalGateId;

    public GateAssignmentRequest() {
    }

    public GateAssignmentRequest(Long flightId, Long departureGateId, Long arrivalGateId) {
        this.flightId = flightId;
        this.departureGateId = departureGateId;
        this.arrivalGateId = arrivalGateId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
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
}
