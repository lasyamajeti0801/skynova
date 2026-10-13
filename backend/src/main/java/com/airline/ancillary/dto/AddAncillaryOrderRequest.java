package com.airline.ancillary.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AddAncillaryOrderRequest {

    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    @NotNull(message = "Ancillary Item ID is required")
    private Long ancillaryItemId;

    private Long passengerId;
    private Long flightId;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity = 1;

    private String specialInstructions;

    public AddAncillaryOrderRequest() {
    }

    public AddAncillaryOrderRequest(Long bookingId, Long ancillaryItemId, Long passengerId,
                                  Long flightId, int quantity, String specialInstructions) {
        this.bookingId = bookingId;
        this.ancillaryItemId = ancillaryItemId;
        this.passengerId = passengerId;
        this.flightId = flightId;
        this.quantity = quantity;
        this.specialInstructions = specialInstructions;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getAncillaryItemId() {
        return ancillaryItemId;
    }

    public void setAncillaryItemId(Long ancillaryItemId) {
        this.ancillaryItemId = ancillaryItemId;
    }

    public Long getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(Long passengerId) {
        this.passengerId = passengerId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }
}
