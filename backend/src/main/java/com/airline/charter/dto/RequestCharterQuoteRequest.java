package com.airline.charter.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RequestCharterQuoteRequest {

    @NotBlank(message = "Client name is required")
    private String clientName;

    @Email(message = "Valid client email is required")
    @NotBlank(message = "Client email is required")
    private String clientEmail;

    @NotNull(message = "Charter aircraft ID is required")
    private Long charterAircraftId;

    @NotNull(message = "Departure airport ID is required")
    private Long departureAirportId;

    @NotNull(message = "Arrival airport ID is required")
    private Long arrivalAirportId;

    @NotNull(message = "Flight date is required")
    private LocalDate flightDate;

    @NotNull(message = "Estimated flight hours is required")
    private BigDecimal flightHoursEstimated;

    public RequestCharterQuoteRequest() {
    }

    public RequestCharterQuoteRequest(String clientName, String clientEmail, Long charterAircraftId,
                                     Long departureAirportId, Long arrivalAirportId,
                                     LocalDate flightDate, BigDecimal flightHoursEstimated) {
        this.clientName = clientName;
        this.clientEmail = clientEmail;
        this.charterAircraftId = charterAircraftId;
        this.departureAirportId = departureAirportId;
        this.arrivalAirportId = arrivalAirportId;
        this.flightDate = flightDate;
        this.flightHoursEstimated = flightHoursEstimated;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public Long getCharterAircraftId() {
        return charterAircraftId;
    }

    public void setCharterAircraftId(Long charterAircraftId) {
        this.charterAircraftId = charterAircraftId;
    }

    public Long getDepartureAirportId() {
        return departureAirportId;
    }

    public void setDepartureAirportId(Long departureAirportId) {
        this.departureAirportId = departureAirportId;
    }

    public Long getArrivalAirportId() {
        return arrivalAirportId;
    }

    public void setArrivalAirportId(Long arrivalAirportId) {
        this.arrivalAirportId = arrivalAirportId;
    }

    public LocalDate getFlightDate() {
        return flightDate;
    }

    public void setFlightDate(LocalDate flightDate) {
        this.flightDate = flightDate;
    }

    public BigDecimal getFlightHoursEstimated() {
        return flightHoursEstimated;
    }

    public void setFlightHoursEstimated(BigDecimal flightHoursEstimated) {
        this.flightHoursEstimated = flightHoursEstimated;
    }
}
