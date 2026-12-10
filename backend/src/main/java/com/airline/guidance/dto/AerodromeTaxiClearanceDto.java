package com.airline.guidance.dto;

import com.airline.guidance.enums.TaxiClearanceStatus;

public class AerodromeTaxiClearanceDto {

    private Long id;
    private String clearanceCode;
    private Long flightId;
    private String flightNumber;
    private String originNode;
    private String destinationNode;
    private String routingPath;
    private String assignedTransponderModeS;
    private Integer assignedPushbackHeading;
    private TaxiClearanceStatus clearanceStatus;
    private String controllerCallsign;

    public AerodromeTaxiClearanceDto() {
    }

    public AerodromeTaxiClearanceDto(Long id, String clearanceCode, Long flightId,
                                    String flightNumber, String originNode,
                                    String destinationNode, String routingPath,
                                    String assignedTransponderModeS, Integer assignedPushbackHeading,
                                    TaxiClearanceStatus clearanceStatus, String controllerCallsign) {
        this.id = id;
        this.clearanceCode = clearanceCode;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.originNode = originNode;
        this.destinationNode = destinationNode;
        this.routingPath = routingPath;
        this.assignedTransponderModeS = assignedTransponderModeS;
        this.assignedPushbackHeading = assignedPushbackHeading;
        this.clearanceStatus = clearanceStatus;
        this.controllerCallsign = controllerCallsign;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClearanceCode() {
        return clearanceCode;
    }

    public void setClearanceCode(String clearanceCode) {
        this.clearanceCode = clearanceCode;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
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
