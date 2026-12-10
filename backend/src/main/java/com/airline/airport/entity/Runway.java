package com.airline.airport.entity;

import com.airline.airport.enums.RunwayStatus;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.ArrayList;
import java.util.List;

/**
 * Runway infrastructure entity with surface dimensions and operational readiness.
 */
@Entity
@Table(
        name = "runways",
        uniqueConstraints = @UniqueConstraint(columnNames = {"airport_id", "runway_identifier"})
)
public class Runway extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "runway_identifier", nullable = false, length = 10)
    private String runwayIdentifier;

    @Column(name = "length_meters", nullable = false)
    private Integer lengthMeters;

    @Column(name = "surface_type", nullable = false, length = 50)
    private String surfaceType = "ASPHALT";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RunwayStatus status = RunwayStatus.OPERATIONAL;

    @OneToMany(mappedBy = "runway", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RunwayMaintenanceWindow> maintenanceWindows = new ArrayList<>();

    public Runway() {
    }

    public Runway(Airport airport, String runwayIdentifier, Integer lengthMeters, String surfaceType, RunwayStatus status) {
        this.airport = airport;
        this.runwayIdentifier = runwayIdentifier;
        this.lengthMeters = lengthMeters;
        this.surfaceType = surfaceType != null ? surfaceType : "ASPHALT";
        this.status = status != null ? status : RunwayStatus.OPERATIONAL;
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
    }

    public String getRunwayIdentifier() {
        return runwayIdentifier;
    }

    public void setRunwayIdentifier(String runwayIdentifier) {
        this.runwayIdentifier = runwayIdentifier;
    }

    public Integer getLengthMeters() {
        return lengthMeters;
    }

    public void setLengthMeters(Integer lengthMeters) {
        this.lengthMeters = lengthMeters;
    }

    public String getSurfaceType() {
        return surfaceType;
    }

    public void setSurfaceType(String surfaceType) {
        this.surfaceType = surfaceType;
    }

    public RunwayStatus getStatus() {
        return status;
    }

    public void setStatus(RunwayStatus status) {
        this.status = status;
    }

    public List<RunwayMaintenanceWindow> getMaintenanceWindows() {
        return maintenanceWindows;
    }

    public void setMaintenanceWindows(List<RunwayMaintenanceWindow> maintenanceWindows) {
        this.maintenanceWindows = maintenanceWindows;
    }
}
