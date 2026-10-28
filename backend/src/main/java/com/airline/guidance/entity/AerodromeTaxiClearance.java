package com.airline.guidance.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import com.airline.guidance.enums.TaxiClearanceStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "aerodrome_taxi_clearances")
public class AerodromeTaxiClearance extends BaseEntity {

    @Column(name = "clearance_code", nullable = false, unique = true, length = 30)
    private String clearanceCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "origin_node", nullable = false, length = 50)
    private String originNode;

    @Column(name = "destination_node", nullable = false, length = 50)
    private String destinationNode;

    @Column(name = "routing_path", nullable = false, length = 255)
    private String routingPath;

    @Column(name = "assigned_transponder_mode_s", nullable = false, length = 10)
    private String assignedTransponderModeS;

    @Column(name = "assigned_pushback_heading")
    private Integer assignedPushbackHeading;

    @Enumerated(EnumType.STRING)
    @Column(name = "clearance_status", nullable = false, length = 20)
    private TaxiClearanceStatus clearanceStatus = TaxiClearanceStatus.ISSUED;

    @Column(name = "controller_callsign", nullable = false, length = 30)
    private String controllerCallsign = "GROUND CONTROL";

    public AerodromeTaxiClearance() {
    }

    public AerodromeTaxiClearance(String clearanceCode, Flight flight, String originNode,
                                  String destinationNode, String routingPath,
                                  String assignedTransponderModeS, Integer assignedPushbackHeading,
                                  TaxiClearanceStatus clearanceStatus, String controllerCallsign) {
        this.clearanceCode = clearanceCode;
        this.flight = flight;
        this.originNode = originNode;
        this.destinationNode = destinationNode;
        this.routingPath = routingPath;
        this.assignedTransponderModeS = assignedTransponderModeS;
        this.assignedPushbackHeading = assignedPushbackHeading;
        this.clearanceStatus = clearanceStatus != null ? clearanceStatus : TaxiClearanceStatus.ISSUED;
        this.controllerCallsign = controllerCallsign != null ? controllerCallsign : "GROUND CONTROL";
    }

    public String getClearanceCode() {
        return clearanceCode;
    }

    public void setClearanceCode(String clearanceCode) {
        this.clearanceCode = clearanceCode;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public String getOriginNode() {
        return originNode;
    }

    public void setOriginNode(String originNode) {
        this.originNode = originNode;
    }

    public String getDestinationNode() {
        return destinationNode;
    }

    public void setDestinationNode(String destinationNode) {
        this.destinationNode = destinationNode;
    }

    public String getRoutingPath() {
        return routingPath;
    }

    public void setRoutingPath(String routingPath) {
        this.routingPath = routingPath;
    }

    public String getAssignedTransponderModeS() {
        return assignedTransponderModeS;
    }

    public void setAssignedTransponderModeS(String assignedTransponderModeS) {
        this.assignedTransponderModeS = assignedTransponderModeS;
    }

    public Integer getAssignedPushbackHeading() {
        return assignedPushbackHeading;
    }

    public void setAssignedPushbackHeading(Integer assignedPushbackHeading) {
        this.assignedPushbackHeading = assignedPushbackHeading;
    }

    public TaxiClearanceStatus getClearanceStatus() {
        return clearanceStatus;
    }

    public void setClearanceStatus(TaxiClearanceStatus clearanceStatus) {
        this.clearanceStatus = clearanceStatus;
    }

    public String getControllerCallsign() {
        return controllerCallsign;
    }

    public void setControllerCallsign(String controllerCallsign) {
        this.controllerCallsign = controllerCallsign;
    }
}
