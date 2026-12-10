package com.airline.booking.entity;

import com.airline.aircraft.enums.CabinClass;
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

/**
 * Join entity associating a booking to specific flight legs (one-way, round trip, or connecting).
 */
@Entity
@Table(
        name = "booking_flights",
        uniqueConstraints = @UniqueConstraint(columnNames = {"booking_id", "flight_id"})
)
public class BookingFlight extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "flight_sequence", nullable = false)
    private int flightSequence = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "cabin_class", nullable = false, length = 20)
    private CabinClass cabinClass = CabinClass.ECONOMY;

    public BookingFlight() {
    }

    public BookingFlight(Booking booking, Flight flight, int flightSequence, CabinClass cabinClass) {
        this.booking = booking;
        this.flight = flight;
        this.flightSequence = flightSequence;
        this.cabinClass = cabinClass != null ? cabinClass : CabinClass.ECONOMY;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public int getFlightSequence() {
        return flightSequence;
    }

    public void setFlightSequence(int flightSequence) {
        this.flightSequence = flightSequence;
    }

    public CabinClass getCabinClass() {
        return cabinClass;
    }

    public void setCabinClass(CabinClass cabinClass) {
        this.cabinClass = cabinClass;
    }
}
