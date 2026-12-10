package com.airline.maintenance.entity;

import com.airline.aircraft.entity.Aircraft;
import com.airline.common.entity.BaseEntity;
import com.airline.maintenance.enums.MaintenanceLogType;
import com.airline.maintenance.enums.MaintenanceStatus;
import com.airline.maintenance.enums.MelCategory;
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
@Table(name = "aircraft_maintenance_logs")
public class AircraftMaintenanceLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(name = "log_number", nullable = false, unique = true, length = 30)
    private String logNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "log_type", nullable = false, length = 40)
    private MaintenanceLogType logType;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "mel_category", nullable = false, length = 30)
    private MelCategory melCategory = MelCategory.NONE;

    @Column(name = "is_grounding", nullable = false)
    private boolean grounding = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private MaintenanceStatus status = MaintenanceStatus.OPEN;

    @Column(name = "reported_by_pilot", length = 100)
    private String reportedByPilot;

    @Column(name = "certified_by_engineer", length = 100)
    private String certifiedByEngineer;

    @Column(name = "action_taken", columnDefinition = "TEXT")
    private String actionTaken;

    @Column(name = "reported_at", nullable = false)
    private Instant reportedAt = Instant.now();

    @Column(name = "closed_at")
    private Instant closedAt;

    public AircraftMaintenanceLog() {
    }

    public AircraftMaintenanceLog(Aircraft aircraft, String logNumber, MaintenanceLogType logType,
                                  String title, String description, MelCategory melCategory,
                                  boolean grounding, String reportedByPilot) {
        this.aircraft = aircraft;
        this.logNumber = logNumber;
        this.logType = logType;
        this.title = title;
        this.description = description;
        this.melCategory = melCategory != null ? melCategory : MelCategory.NONE;
        this.grounding = grounding;
        this.reportedByPilot = reportedByPilot;
        this.status = MaintenanceStatus.OPEN;
        this.reportedAt = Instant.now();
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    public String getLogNumber() {
        return logNumber;
    }

    public void setLogNumber(String logNumber) {
        this.logNumber = logNumber;
    }

    public MaintenanceLogType getLogType() {
        return logType;
    }

    public void setLogType(MaintenanceLogType logType) {
        this.logType = logType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public MelCategory getMelCategory() {
        return melCategory;
    }

    public void setMelCategory(MelCategory melCategory) {
        this.melCategory = melCategory;
    }

    public boolean isGrounding() {
        return grounding;
    }

    public void setGrounding(boolean grounding) {
        this.grounding = grounding;
    }

    public MaintenanceStatus getStatus() {
        return status;
    }

    public void setStatus(MaintenanceStatus status) {
        this.status = status;
    }

    public String getReportedByPilot() {
        return reportedByPilot;
    }

    public void setReportedByPilot(String reportedByPilot) {
        this.reportedByPilot = reportedByPilot;
    }

    public String getCertifiedByEngineer() {
        return certifiedByEngineer;
    }

    public void setCertifiedByEngineer(String certifiedByEngineer) {
        this.certifiedByEngineer = certifiedByEngineer;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }

    public Instant getReportedAt() {
        return reportedAt;
    }

    public void setReportedAt(Instant reportedAt) {
        this.reportedAt = reportedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }
}
