package com.airline.loyalty.dto;

import com.airline.aircraft.enums.CabinClass;
import jakarta.validation.constraints.NotNull;

public class AccrueFlightMilesRequest {

    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotNull(message = "Cabin class is required")
    private CabinClass cabinClass;

    public AccrueFlightMilesRequest() {
    }

    public AccrueFlightMilesRequest(Long bookingId, Long flightId, CabinClass cabinClass) {
        this.bookingId = bookingId;
        this.flightId = flightId;
        this.cabinClass = cabinClass;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public CabinClass getCabinClass() {
        return cabinClass;
    }

    public void setCabinClass(CabinClass cabinClass) {
        this.cabinClass = cabinClass;
    }
}
