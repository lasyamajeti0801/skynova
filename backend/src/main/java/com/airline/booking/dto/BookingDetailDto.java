package com.airline.booking.dto;

import com.airline.booking.enums.BookingStatus;
import com.airline.flight.dto.FlightDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class BookingDetailDto {

    private Long id;
    private String pnr;
    private String contactEmail;
    private String contactPhone;
    private BookingStatus bookingStatus;
    private BigDecimal totalAmount;
    private String currency;
    private String bookingReference;
    private List<PassengerDto> passengers;
    private List<FlightDto> flights;
    private Instant createdAt;

    public BookingDetailDto() {
    }

    public BookingDetailDto(Long id, String pnr, String contactEmail, String contactPhone,
                            BookingStatus bookingStatus, BigDecimal totalAmount, String currency,
                            String bookingReference, List<PassengerDto> passengers,
                            List<FlightDto> flights, Instant createdAt) {
        this.id = id;
        this.pnr = pnr;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.bookingStatus = bookingStatus;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.bookingReference = bookingReference;
        this.passengers = passengers;
        this.flights = flights;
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

    public List<PassengerDto> getPassengers() {
        return passengers;
    }

    public void setPassengers(List<PassengerDto> passengers) {
        this.passengers = passengers;
    }

    public List<FlightDto> getFlights() {
        return flights;
    }

    public void setFlights(List<FlightDto> flights) {
        this.flights = flights;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
