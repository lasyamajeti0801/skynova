package com.airline.booking.entity;

import com.airline.aircraft.entity.Seat;
import com.airline.booking.enums.SeatAllocationStatus;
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
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Concurrency-safe seat allocation record ensuring zero double-booking on any flight leg.
 */
@Entity
@Table(
        name = "flight_seat_allocations",
        uniqueConstraints = @UniqueConstraint(columnNames = {"flight_id", "seat_id"})
)
public class FlightSeatAllocation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passenger_id", nullable = false)
    private Passenger passenger;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Enumerated(EnumType.STRING)
    @Column(name = "allocation_status", nullable = false, length = 20)
    private SeatAllocationStatus allocationStatus = SeatAllocationStatus.LOCKED;

    @Column(name = "lock_expiration_time", nullable = false)
    private Instant lockExpirationTime;

    @Column(name = "seat_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal seatPrice = BigDecimal.ZERO;

    public FlightSeatAllocation() {
    }

    public FlightSeatAllocation(Flight flight, Seat seat, Passenger passenger, Booking booking,
                                Instant lockExpirationTime, BigDecimal seatPrice) {
        this.flight = flight;
        this.seat = seat;
        this.passenger = passenger;
        this.booking = booking;
        this.lockExpirationTime = lockExpirationTime;
        this.seatPrice = seatPrice != null ? seatPrice : BigDecimal.ZERO;
        this.allocationStatus = SeatAllocationStatus.LOCKED;
    }

    public boolean isLockActive() {
        return this.allocationStatus == SeatAllocationStatus.LOCKED &&
                Instant.now().isBefore(this.lockExpirationTime);
    }

    public boolean isOccupied() {
        return this.allocationStatus == SeatAllocationStatus.CONFIRMED || isLockActive();
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public SeatAllocationStatus getAllocationStatus() {
        return allocationStatus;
    }

    public void setAllocationStatus(SeatAllocationStatus allocationStatus) {
        this.allocationStatus = allocationStatus;
    }

    public Instant getLockExpirationTime() {
        return lockExpirationTime;
    }

    public void setLockExpirationTime(Instant lockExpirationTime) {
        this.lockExpirationTime = lockExpirationTime;
    }

    public BigDecimal getSeatPrice() {
        return seatPrice;
    }

    public void setSeatPrice(BigDecimal seatPrice) {
        this.seatPrice = seatPrice;
    }
}
