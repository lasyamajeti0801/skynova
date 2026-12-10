package com.airline.navigation.dto;

import com.airline.navigation.enums.NavigationProcedureType;

import java.util.List;

public class NavigationProcedureDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String procedureName;
    private NavigationProcedureType procedureType;
    private String procedureTypeDescription;
    private String runwayIdentifier;
    private int transitionAltitudeFeet;
    private int initialAssignedAltitude;
    private List<NavigationProcedureWaypointDto> waypoints;

    public NavigationProcedureDto() {
    }

    public NavigationProcedureDto(Long id, Long airportId, String airportIata,
                                  String procedureName, NavigationProcedureType procedureType,
                                  String procedureTypeDescription, String runwayIdentifier,
                                  int transitionAltitudeFeet, int initialAssignedAltitude,
                                  List<NavigationProcedureWaypointDto> waypoints) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.procedureName = procedureName;
        this.procedureType = procedureType;
        this.procedureTypeDescription = procedureTypeDescription;
        this.runwayIdentifier = runwayIdentifier;
        this.transitionAltitudeFeet = transitionAltitudeFeet;
        this.initialAssignedAltitude = initialAssignedAltitude;
        this.waypoints = waypoints;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAirportId() {
        return airportId;
    }

    public void setAirportId(Long airportId) {
        this.airportId = airportId;
    }

    public String getAirportIata() {
        return airportIata;
    }

    public void setAirportIata(String airportIata) {
        this.airportIata = airportIata;
    }

    public String getProcedureName() {
        return procedureName;
    }

    public void setProcedureName(String procedureName) {
        this.procedureName = procedureName;
    }

    public NavigationProcedureType getProcedureType() {
        return procedureType;
    }

    public void setProcedureType(NavigationProcedureType procedureType) {
        this.procedureType = procedureType;
    }

    public String getProcedureTypeDescription() {
        return procedureTypeDescription;
    }

    public void setProcedureTypeDescription(String procedureTypeDescription) {
        this.procedureTypeDescription = procedureTypeDescription;
    }

    public String getRunwayIdentifier() {
        return runwayIdentifier;
    }

    public void setRunwayIdentifier(String runwayIdentifier) {
        this.runwayIdentifier = runwayIdentifier;
    }

    public int getTransitionAltitudeFeet() {
        return transitionAltitudeFeet;
    }

    public void setTransitionAltitudeFeet(int transitionAltitudeFeet) {
        this.transitionAltitudeFeet = transitionAltitudeFeet;
    }

    public int getInitialAssignedAltitude() {
        return initialAssignedAltitude;
    }

    public void setInitialAssignedAltitude(int initialAssignedAltitude) {
        this.initialAssignedAltitude = initialAssignedAltitude;
    }

    public List<NavigationProcedureWaypointDto> getWaypoints() {
        return waypoints;
    }

    public void setWaypoints(List<NavigationProcedureWaypointDto> waypoints) {
        this.waypoints = waypoints;
    }
}
