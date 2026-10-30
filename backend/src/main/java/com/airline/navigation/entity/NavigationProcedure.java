package com.airline.navigation.entity;

import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import com.airline.navigation.enums.NavigationProcedureType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "navigation_procedures",
        uniqueConstraints = @UniqueConstraint(columnNames = {"airport_id", "procedure_name", "procedure_type", "runway_identifier"})
)
public class NavigationProcedure extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "procedure_name", nullable = false, length = 50)
    private String procedureName;

    @Enumerated(EnumType.STRING)
    @Column(name = "procedure_type", nullable = false, length = 30)
    private NavigationProcedureType procedureType;

    @Column(name = "runway_identifier", nullable = false, length = 10)
    private String runwayIdentifier;

    @Column(name = "transition_altitude_feet", nullable = false)
    private int transitionAltitudeFeet = 18000;

    @Column(name = "initial_assigned_altitude", nullable = false)
    private int initialAssignedAltitude = 5000;

    @OneToMany(mappedBy = "procedure", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sequenceNumber ASC")
    private List<NavigationProcedureWaypoint> waypoints = new ArrayList<>();

    public NavigationProcedure() {
    }

    public NavigationProcedure(Airport airport, String procedureName, NavigationProcedureType procedureType,
                               String runwayIdentifier, int transitionAltitudeFeet, int initialAssignedAltitude) {
        this.airport = airport;
        this.procedureName = procedureName;
        this.procedureType = procedureType;
        this.runwayIdentifier = runwayIdentifier;
        this.transitionAltitudeFeet = transitionAltitudeFeet;
        this.initialAssignedAltitude = initialAssignedAltitude;
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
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

    public List<NavigationProcedureWaypoint> getWaypoints() {
        return waypoints;
    }

    public void setWaypoints(List<NavigationProcedureWaypoint> waypoints) {
        this.waypoints = waypoints;
    }

    public void addWaypoint(NavigationProcedureWaypoint waypoint) {
        waypoints.add(waypoint);
        waypoint.setProcedure(this);
    }
}
