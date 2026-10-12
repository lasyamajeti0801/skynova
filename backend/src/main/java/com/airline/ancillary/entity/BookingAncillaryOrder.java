package com.airline.ancillary.entity;

import com.airline.ancillary.enums.AncillaryOrderStatus;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.Passenger;
import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "booking_ancillary_orders")
public class BookingAncillaryOrder extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ancillary_item_id", nullable = false)
    private AncillaryItem ancillaryItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passenger_id")
    private Passenger passenger;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id")
    private Flight flight;

    @Column(name = "quantity", nullable = false)
    private int quantity = 1;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AncillaryOrderStatus status = AncillaryOrderStatus.CONFIRMED;

    @Column(name = "special_instructions", length = 255)
    private String specialInstructions;

    public BookingAncillaryOrder() {
    }

    public BookingAncillaryOrder(Booking booking, AncillaryItem ancillaryItem, Passenger passenger,
                                 Flight flight, int quantity, BigDecimal unitPrice,
                                 BigDecimal totalPrice, String specialInstructions) {
        this.booking = booking;
        this.ancillaryItem = ancillaryItem;
        this.passenger = passenger;
        this.flight = flight;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.status = AncillaryOrderStatus.CONFIRMED;
        this.specialInstructions = specialInstructions;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public AncillaryItem getAncillaryItem() {
        return ancillaryItem;
    }

    public void setAncillaryItem(AncillaryItem ancillaryItem) {
        this.ancillaryItem = ancillaryItem;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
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
}
