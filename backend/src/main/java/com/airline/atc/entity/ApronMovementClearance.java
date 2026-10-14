package com.airline.atc.entity;

import com.airline.atc.enums.ClearanceStatus;
import com.airline.atc.enums.ClearanceType;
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

import java.time.Instant;

@Entity
@Table(name = "apron_movement_clearances")
public class ApronMovementClearance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Enumerated(EnumType.STRING)
    @Column(name = "clearance_type", nullable = false, length = 30)
    private ClearanceType clearanceType;

    @Column(name = "assigned_route", nullable = false, length = 255)
    private String assignedRoute;

    @Column(name = "issued_by_controller", nullable = false, length = 50)
    private String issuedByController;

    @Column(name = "assigned_frequency", nullable = false, length = 15)
    private String assignedFrequency = "121.900 MHz";

    @Column(name = "transponder_squawk", nullable = false, length = 4)
    private String transponderSquawk = "4721";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ClearanceStatus status = ClearanceStatus.ISSUED;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt = Instant.now();

    public ApronMovementClearance() {
    }

    public ApronMovementClearance(Flight flight, ClearanceType clearanceType, String assignedRoute,
                                  String issuedByController, String assignedFrequency,
                                  String transponderSquawk) {
        this.flight = flight;
        this.clearanceType = clearanceType;
        this.assignedRoute = assignedRoute;
        this.issuedByController = issuedByController;
        this.assignedFrequency = assignedFrequency != null ? assignedFrequency : "121.900 MHz";
        this.transponderSquawk = transponderSquawk != null ? transponderSquawk : "4721";
        this.status = ClearanceStatus.ISSUED;
        this.issuedAt = Instant.now();
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public ClearanceType getClearanceType() {
        return clearanceType;
    }

    public void setClearanceType(ClearanceType clearanceType) {
        this.clearanceType = clearanceType;
    }

    public String getAssignedRoute() {
        return assignedRoute;
    }

    public void setAssignedRoute(String assignedRoute) {
        this.assignedRoute = assignedRoute;
    }

    public String getIssuedByController() {
        return issuedByController;
    }

    public void setIssuedByController(String issuedByController) {
        this.issuedByController = issuedByController;
    }

    public String getAssignedFrequency() {
        return assignedFrequency;
    }

    public void setAssignedFrequency(String assignedFrequency) {
        this.assignedFrequency = assignedFrequency;
    }

    public String getTransponderSquawk() {
        return transponderSquawk;
    }

    public void setTransponderSquawk(String transponderSquawk) {
        this.transponderSquawk = transponderSquawk;
    }

    public ClearanceStatus getStatus() {
        return status;
    }

    public void setStatus(ClearanceStatus status) {
        this.status = status;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }
}
