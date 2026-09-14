package com.airline.flight.entity;

import com.airline.aircraft.entity.Aircraft;
import com.airline.airport.entity.Gate;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Real-time aircraft ground turnaround progress tracking milestone completion.
 */
@Entity
@Table(name = "flight_turnarounds")
public class FlightTurnaround extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false, unique = true)
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gate_id")
    private Gate gate;

    @Column(name = "target_departure_time", nullable = false)
    private Instant targetDepartureTime;

    @Column(name = "cleaning_completed", nullable = false)
    private boolean cleaningCompleted = false;

    @Column(name = "refueling_completed", nullable = false)
    private boolean refuelingCompleted = false;

    @Column(name = "catering_completed", nullable = false)
    private boolean cateringCompleted = false;

    @Column(name = "baggage_loaded", nullable = false)
    private boolean baggageLoaded = false;

    @Column(name = "boarding_commenced", nullable = false)
    private boolean boardingCommenced = false;

    @Column(name = "turnaround_notes", length = 255)
    private String turnaroundNotes;

    public FlightTurnaround() {
    }

    public FlightTurnaround(Flight flight, Aircraft aircraft, Gate gate, Instant targetDepartureTime) {
        this.flight = flight;
        this.aircraft = aircraft;
        this.gate = gate;
        this.targetDepartureTime = targetDepartureTime;
    }

    public int getCompletionPercentage() {
        int count = 0;
        if (cleaningCompleted) count++;
        if (refuelingCompleted) count++;
        if (cateringCompleted) count++;
        if (baggageLoaded) count++;
        if (boardingCommenced) count++;
        return (count * 100) / 5;
    }

    public boolean isAllMilestonesCompleted() {
        return cleaningCompleted && refuelingCompleted && cateringCompleted && baggageLoaded && boardingCommenced;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    public Gate getGate() {
        return gate;
    }

    public void setGate(Gate gate) {
        this.gate = gate;
    }

    public Instant getTargetDepartureTime() {
        return targetDepartureTime;
    }

    public void setTargetDepartureTime(Instant targetDepartureTime) {
        this.targetDepartureTime = targetDepartureTime;
    }

    public boolean isCleaningCompleted() {
        return cleaningCompleted;
    }

    public void setCleaningCompleted(boolean cleaningCompleted) {
        this.cleaningCompleted = cleaningCompleted;
    }

    public boolean isRefuelingCompleted() {
        return refuelingCompleted;
    }

    public void setRefuelingCompleted(boolean refuelingCompleted) {
        this.refuelingCompleted = refuelingCompleted;
    }

    public boolean isCateringCompleted() {
        return cateringCompleted;
    }

    public void setCateringCompleted(boolean cateringCompleted) {
        this.cateringCompleted = cateringCompleted;
    }

    public boolean isBaggageLoaded() {
        return baggageLoaded;
    }

    public void setBaggageLoaded(boolean baggageLoaded) {
        this.baggageLoaded = baggageLoaded;
    }

    public boolean isBoardingCommenced() {
        return boardingCommenced;
    }

    public void setBoardingCommenced(boolean boardingCommenced) {
        this.boardingCommenced = boardingCommenced;
    }

    public String getTurnaroundNotes() {
        return turnaroundNotes;
    }

    public void setTurnaroundNotes(String turnaroundNotes) {
        this.turnaroundNotes = turnaroundNotes;
    }
}
