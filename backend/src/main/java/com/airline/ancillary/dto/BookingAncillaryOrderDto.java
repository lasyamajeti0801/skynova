package com.airline.ancillary.dto;

import com.airline.ancillary.enums.AncillaryCategory;
import com.airline.ancillary.enums.AncillaryOrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class BookingAncillaryOrderDto {

    private Long id;
    private Long bookingId;
    private Long ancillaryItemId;
    private String serviceCode;
    private String title;
    private AncillaryCategory category;
    private Long passengerId;
    private String passengerName;
    private Long flightId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private AncillaryOrderStatus status;
    private String specialInstructions;
    private Instant createdAt;

    public BookingAncillaryOrderDto() {
    }

    public BookingAncillaryOrderDto(Long id, Long bookingId, Long ancillaryItemId,
                                   String serviceCode, String title, AncillaryCategory category,
                                   Long passengerId, String passengerName, Long flightId,
                                   int quantity, BigDecimal unitPrice, BigDecimal totalPrice,
                                   AncillaryOrderStatus status, String specialInstructions,
                                   Instant createdAt) {
        this.id = id;
        this.bookingId = bookingId;
        this.ancillaryItemId = ancillaryItemId;
        this.serviceCode = serviceCode;
        this.title = title;
        this.category = category;
        this.passengerId = passengerId;
        this.passengerName = passengerName;
        this.flightId = flightId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.status = status;
        this.specialInstructions = specialInstructions;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getServiceCode() {
        return serviceCode;
    }

    public void setServiceCode(String serviceCode) {
        this.serviceCode = serviceCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public AncillaryCategory getCategory() {
        return category;
    }

    public void setCategory(AncillaryCategory category) {
        this.category = category;
    }

    public Long getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(Long passengerId) {
        this.passengerId = passengerId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public AncillaryOrderStatus getStatus() {
        return status;
    }

    public void setStatus(AncillaryOrderStatus status) {
        this.status = status;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
