package com.airline.booking.dto;

import com.airline.booking.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class BookingDto {

    private Long id;
    private String pnr;
    private String contactEmail;
    private String contactPhone;
    private BookingStatus bookingStatus;
    private BigDecimal totalAmount;
    private String currency;
    private String bookingReference;
    private int passengerCount;
    private List<String> flightNumbers;
    private Instant createdAt;

    public BookingDto() {
    }

    public BookingDto(Long id, String pnr, String contactEmail, String contactPhone,
                      BookingStatus bookingStatus, BigDecimal totalAmount, String currency,
                      String bookingReference, int passengerCount, List<String> flightNumbers,
                      Instant createdAt) {
        this.id = id;
        this.pnr = pnr;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.bookingStatus = bookingStatus;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.bookingReference = bookingReference;
        this.passengerCount = passengerCount;
        this.flightNumbers = flightNumbers;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public void setBookingReference(String bookingReference) {
        this.bookingReference = bookingReference;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    public void setPassengerCount(int passengerCount) {
        this.passengerCount = passengerCount;
    }

    public List<String> getFlightNumbers() {
        return flightNumbers;
    }

    public void setFlightNumbers(List<String> flightNumbers) {
        this.flightNumbers = flightNumbers;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
