package com.airline.booking.dto;

import jakarta.validation.constraints.NotNull;

public class LockSeatRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotNull(message = "Seat ID is required")
    private Long seatId;

    @NotNull(message = "Passenger index or ID is required")
    private Long passengerId;

    private Long bookingId;

    public LockSeatRequest() {
    }

    public LockSeatRequest(Long flightId, Long seatId, Long passengerId, Long bookingId) {
        this.flightId = flightId;
        this.seatId = seatId;
        this.passengerId = passengerId;
        this.bookingId = bookingId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public Long getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(Long passengerId) {
        this.passengerId = passengerId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }
}
