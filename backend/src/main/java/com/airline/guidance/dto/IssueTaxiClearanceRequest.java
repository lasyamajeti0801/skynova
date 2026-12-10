package com.airline.guidance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IssueTaxiClearanceRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotBlank(message = "Origin node is required")
    private String originNode;

    @NotBlank(message = "Destination node is required")
    private String destinationNode;

    @NotBlank(message = "Routing path is required")
    private String routingPath;

    @NotBlank(message = "Transponder Mode S is required")
    private String assignedTransponderModeS;

    private Integer assignedPushbackHeading;

    private String controllerCallsign = "GROUND CONTROL";

    public IssueTaxiClearanceRequest() {
    }

    public IssueTaxiClearanceRequest(Long flightId, String originNode, String destinationNode,
                                    String routingPath, String assignedTransponderModeS,
                                    Integer assignedPushbackHeading, String controllerCallsign) {
        this.flightId = flightId;
        this.originNode = originNode;
        this.destinationNode = destinationNode;
        this.routingPath = routingPath;
        this.assignedTransponderModeS = assignedTransponderModeS;
        this.assignedPushbackHeading = assignedPushbackHeading;
        this.controllerCallsign = controllerCallsign != null ? controllerCallsign : "GROUND CONTROL";
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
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

    public String getControllerCallsign() {
        return controllerCallsign;
    }

    public void setControllerCallsign(String controllerCallsign) {
        this.controllerCallsign = controllerCallsign;
    }
}
