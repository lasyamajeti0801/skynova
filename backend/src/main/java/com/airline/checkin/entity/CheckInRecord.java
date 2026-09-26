package com.airline.checkin.entity;

import com.airline.aircraft.entity.Seat;
import com.airline.airport.entity.Gate;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.Passenger;
import com.airline.checkin.enums.CheckInStatus;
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

@Entity
@Table(
        name = "check_in_records",
        uniqueConstraints = @UniqueConstraint(columnNames = {"flight_id", "passenger_id"})
)
public class CheckInRecord extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "passenger_id", nullable = false)
    private Passenger passenger;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(name = "sequence_number", nullable = false)
    private int sequenceNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "check_in_status", nullable = false, length = 20)
    private CheckInStatus checkInStatus = CheckInStatus.CHECKED_IN;

    @Column(name = "checked_in_at", nullable = false)
    private Instant checkedInAt = Instant.now();

    @Column(name = "boarded_at")
    private Instant boardedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gate_id")
    private Gate gate;

    @Column(name = "barcode_payload", nullable = false, unique = true, columnDefinition = "TEXT")
    private String barcodePayload;

    @Column(name = "baggage_count", nullable = false)
    private int baggageCount = 0;

    @Column(name = "baggage_total_weight_kg", precision = 5, scale = 2)
    private BigDecimal baggageTotalWeightKg = BigDecimal.ZERO;

    public CheckInRecord() {
    }

    public CheckInRecord(Booking booking, Flight flight, Passenger passenger, Seat seat,
                         int sequenceNumber, Gate gate, String barcodePayload,
                         int baggageCount, BigDecimal baggageTotalWeightKg) {
        this.booking = booking;
        this.flight = flight;
        this.passenger = passenger;
        this.seat = seat;
        this.sequenceNumber = sequenceNumber;
        this.gate = gate;
        this.barcodePayload = barcodePayload;
        this.baggageCount = baggageCount;
        this.baggageTotalWeightKg = baggageTotalWeightKg != null ? baggageTotalWeightKg : BigDecimal.ZERO;
        this.checkInStatus = CheckInStatus.CHECKED_IN;
        this.checkedInAt = Instant.now();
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

    public Passenger getPassenger() {
        return passenger;
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(int sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public CheckInStatus getCheckInStatus() {
        return checkInStatus;
    }

    public void setCheckInStatus(CheckInStatus checkInStatus) {
        this.checkInStatus = checkInStatus;
    }

    public Instant getCheckedInAt() {
        return checkedInAt;
    }

    public void setCheckedInAt(Instant checkedInAt) {
        this.checkedInAt = checkedInAt;
    }

    public Instant getBoardedAt() {
        return boardedAt;
    }

    public void setBoardedAt(Instant boardedAt) {
        this.boardedAt = boardedAt;
    }

    public Gate getGate() {
        return gate;
    }

    public void setGate(Gate gate) {
        this.gate = gate;
    }

    public String getBarcodePayload() {
        return barcodePayload;
    }

    public void setBarcodePayload(String barcodePayload) {
        this.barcodePayload = barcodePayload;
    }

    public int getBaggageCount() {
        return baggageCount;
    }

    public void setBaggageCount(int baggageCount) {
        this.baggageCount = baggageCount;
    }

    public BigDecimal getBaggageTotalWeightKg() {
        return baggageTotalWeightKg;
    }

    public void setBaggageTotalWeightKg(BigDecimal baggageTotalWeightKg) {
        this.baggageTotalWeightKg = baggageTotalWeightKg;
    }
}
