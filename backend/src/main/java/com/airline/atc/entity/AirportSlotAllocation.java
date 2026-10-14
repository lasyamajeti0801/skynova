package com.airline.atc.entity;

import com.airline.airline.entity.Airline;
import com.airline.airport.entity.Airport;
import com.airline.atc.enums.SlotMovementType;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalTime;

@Entity
@Table(name = "airport_slot_allocations")
public class AirportSlotAllocation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airline_id", nullable = false)
    private Airline airline;

    @Column(name = "slot_time", nullable = false)
    private LocalTime slotTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, length = 20)
    private SlotMovementType movementType;

    @Column(name = "season", nullable = false, length = 10)
    private String season;

    @Column(name = "historical_precedence", nullable = false)
    private boolean historicalPrecedence = true;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "ALLOCATED";

    public AirportSlotAllocation() {
    }

    public AirportSlotAllocation(Airport airport, Airline airline, LocalTime slotTime,
                                 SlotMovementType movementType, String season,
                                 boolean historicalPrecedence, String status) {
        this.airport = airport;
        this.airline = airline;
        this.slotTime = slotTime;
        this.movementType = movementType;
        this.season = season;
        this.historicalPrecedence = historicalPrecedence;
        this.status = status != null ? status : "ALLOCATED";
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
    }

    public Airline getAirline() {
        return airline;
    }

    public void setAirline(Airline airline) {
        this.airline = airline;
    }

    public LocalTime getSlotTime() {
        return slotTime;
    }

    public void setSlotTime(LocalTime slotTime) {
        this.slotTime = slotTime;
    }

    public SlotMovementType getMovementType() {
        return movementType;
    }

    public void setMovementType(SlotMovementType movementType) {
        this.movementType = movementType;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public boolean isHistoricalPrecedence() {
        return historicalPrecedence;
    }

    public void setHistoricalPrecedence(boolean historicalPrecedence) {
        this.historicalPrecedence = historicalPrecedence;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
