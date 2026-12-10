package com.airline.navigation.dto;

import com.airline.navigation.enums.NavigationProcedureType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateNavigationProcedureRequest {

    @NotNull(message = "Airport ID is required")
    private Long airportId;

    @NotBlank(message = "Procedure name is required")
    private String procedureName;

    @NotNull(message = "Procedure type is required")
    private NavigationProcedureType procedureType;

    @NotBlank(message = "Runway identifier is required")
    private String runwayIdentifier;

    private int transitionAltitudeFeet = 18000;

    private int initialAssignedAltitude = 5000;

    public CreateNavigationProcedureRequest() {
    }

    public CreateNavigationProcedureRequest(Long airportId, String procedureName,
                                           NavigationProcedureType procedureType,
                                           String runwayIdentifier, int transitionAltitudeFeet,
                                           int initialAssignedAltitude) {
        this.airportId = airportId;
        this.procedureName = procedureName;
        this.procedureType = procedureType;
        this.runwayIdentifier = runwayIdentifier;
        this.transitionAltitudeFeet = transitionAltitudeFeet;
        this.initialAssignedAltitude = initialAssignedAltitude;
    }

    public Long getAirportId() {
        return airportId;
    }

    public void setAirportId(Long airportId) {
        this.airportId = airportId;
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
}
