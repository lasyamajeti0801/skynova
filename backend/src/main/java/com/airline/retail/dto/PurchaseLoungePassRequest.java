package com.airline.retail.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class PurchaseLoungePassRequest {

    @NotNull(message = "Lounge ID is required")
    private Long loungeId;

    private Long bookingId;

    @NotBlank(message = "Passenger name is required")
    private String passengerName;

    private LocalDate validDate = LocalDate.now();

    public PurchaseLoungePassRequest() {
    }

    public PurchaseLoungePassRequest(Long loungeId, Long bookingId, String passengerName, LocalDate validDate) {
        this.loungeId = loungeId;
        this.bookingId = bookingId;
        this.passengerName = passengerName;
        this.validDate = validDate != null ? validDate : LocalDate.now();
    }

    public Long getLoungeId() {
        return loungeId;
    }

    public void setLoungeId(Long loungeId) {
        this.loungeId = loungeId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public LocalDate getValidDate() {
        return validDate;
    }

    public void setValidDate(LocalDate validDate) {
        this.validDate = validDate;
    }
}
