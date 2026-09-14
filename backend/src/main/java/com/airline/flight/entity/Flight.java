package com.airline.flight.entity;

import com.airline.aircraft.entity.Aircraft;
import com.airline.airline.entity.Airline;
import com.airline.airport.entity.Gate;
import com.airline.airport.entity.Runway;
import com.airline.common.entity.BaseEntity;
import com.airline.flight.enums.DelayReason;
import com.airline.flight.enums.FlightStatus;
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
 * Scheduled commercial flight operation linking aircraft, route, gates, and runways.
 */
@Entity
@Table(
        name = "flights",
        uniqueConstraints = @UniqueConstraint(columnNames = {"flight_number", "scheduled_departure_time"})
)
public class Flight extends BaseEntity {

    @Column(name = "flight_number", nullable = false, length = 10)
    private String flightNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airline_id", nullable = false)
    private Airline airline;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departure_gate_id")
    private Gate departureGate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arrival_gate_id")
    private Gate arrivalGate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departure_runway_id")
    private Runway departureRunway;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arrival_runway_id")
    private Runway arrivalRunway;

    @Column(name = "scheduled_departure_time", nullable = false)
    private Instant scheduledDepartureTime;

    @Column(name = "scheduled_arrival_time", nullable = false)
    private Instant scheduledArrivalTime;

    @Column(name = "actual_departure_time")
    private Instant actualDepartureTime;

    @Column(name = "actual_arrival_time")
    private Instant actualArrivalTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FlightStatus status = FlightStatus.SCHEDULED;

    @Column(name = "delay_minutes", nullable = false)
    private int delayMinutes = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "delay_reason", length = 30)
    private DelayReason delayReason;

    @Column(name = "cancellation_reason", length = 255)
    private String cancellationReason;

    @Column(name = "base_fare", nullable = false, precision = 10, scale = 2)
    private BigDecimal baseFare;

    @Column(name = "economy_seats_available", nullable = false)
    private int economySeatsAvailable = 0;

    @Column(name = "business_seats_available", nullable = false)
    private int businessSeatsAvailable = 0;

    @Column(name = "first_class_seats_available", nullable = false)
    private int firstClassSeatsAvailable = 0;

    public Flight() {
    }

    public Flight(String flightNumber, Airline airline, Route route, Aircraft aircraft,
                  Instant scheduledDepartureTime, Instant scheduledArrivalTime, BigDecimal baseFare) {
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.route = route;
        this.aircraft = aircraft;
        this.scheduledDepartureTime = scheduledDepartureTime;
        this.scheduledArrivalTime = scheduledArrivalTime;
        this.baseFare = baseFare;
        this.status = FlightStatus.SCHEDULED;
    }

    public boolean isDelayed() {
        return this.status == FlightStatus.DELAYED || this.delayMinutes > 0;
    }

    public boolean isCancelled() {
        return this.status == FlightStatus.CANCELLED;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public Airline getAirline() {
        return airline;
    }

    public void setAirline(Airline airline) {
        this.airline = airline;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    public Gate getDepartureGate() {
        return departureGate;
    }

    public void setDepartureGate(Gate departureGate) {
        this.departureGate = departureGate;
    }

    public Gate getArrivalGate() {
        return arrivalGate;
    }

    public void setArrivalGate(Gate arrivalGate) {
        this.arrivalGate = arrivalGate;
    }

    public Runway getDepartureRunway() {
        return departureRunway;
    }

    public void setDepartureRunway(Runway departureRunway) {
        this.departureRunway = departureRunway;
    }

    public Runway getArrivalRunway() {
        return arrivalRunway;
    }

    public void setArrivalRunway(Runway arrivalRunway) {
        this.arrivalRunway = arrivalRunway;
    }

    public Instant getScheduledDepartureTime() {
        return scheduledDepartureTime;
    }

    public void setScheduledDepartureTime(Instant scheduledDepartureTime) {
        this.scheduledDepartureTime = scheduledDepartureTime;
    }

    public Instant getScheduledArrivalTime() {
        return scheduledArrivalTime;
    }

    public void setScheduledArrivalTime(Instant scheduledArrivalTime) {
        this.scheduledArrivalTime = scheduledArrivalTime;
    }

    public Instant getActualDepartureTime() {
        return actualDepartureTime;
    }

    public void setActualDepartureTime(Instant actualDepartureTime) {
        this.actualDepartureTime = actualDepartureTime;
    }

    public Instant getActualArrivalTime() {
        return actualArrivalTime;
    }

    public void setActualArrivalTime(Instant actualArrivalTime) {
        this.actualArrivalTime = actualArrivalTime;
    }

    public FlightStatus getStatus() {
        return status;
    }

    public void setStatus(FlightStatus status) {
        this.status = status;
    }

    public int getDelayMinutes() {
        return delayMinutes;
    }

    public void setDelayMinutes(int delayMinutes) {
        this.delayMinutes = delayMinutes;
    }

    public DelayReason getDelayReason() {
        return delayReason;
    }

    public void setDelayReason(DelayReason delayReason) {
        this.delayReason = delayReason;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public BigDecimal getBaseFare() {
        return baseFare;
    }

    public void setBaseFare(BigDecimal baseFare) {
        this.baseFare = baseFare;
    }

    public int getEconomySeatsAvailable() {
        return economySeatsAvailable;
    }

    public void setEconomySeatsAvailable(int economySeatsAvailable) {
        this.economySeatsAvailable = economySeatsAvailable;
    }

    public int getBusinessSeatsAvailable() {
        return businessSeatsAvailable;
    }

    public void setBusinessSeatsAvailable(int businessSeatsAvailable) {
        this.businessSeatsAvailable = businessSeatsAvailable;
    }

    public int getFirstClassSeatsAvailable() {
        return firstClassSeatsAvailable;
    }

    public void setFirstClassSeatsAvailable(int firstClassSeatsAvailable) {
        this.firstClassSeatsAvailable = firstClassSeatsAvailable;
    }
}
