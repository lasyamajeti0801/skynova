package com.airline.maintenance.dto;

import com.airline.maintenance.enums.MaintenanceLogType;
import com.airline.maintenance.enums.MaintenanceStatus;
import com.airline.maintenance.enums.MelCategory;

import java.time.Instant;

public class MaintenanceLogDto {

    private Long id;
    private Long aircraftId;
    private String aircraftRegistration;
    private String aircraftModel;
    private String logNumber;
    private MaintenanceLogType logType;
    private String title;
    private String description;
    private MelCategory melCategory;
    private boolean grounding;
    private MaintenanceStatus status;
    private String reportedByPilot;
    private String certifiedByEngineer;
    private String actionTaken;
    private Instant reportedAt;
    private Instant closedAt;

    public MaintenanceLogDto() {
    }

    public MaintenanceLogDto(Long id, Long aircraftId, String aircraftRegistration, String aircraftModel,
                             String logNumber, MaintenanceLogType logType, String title, String description,
                             MelCategory melCategory, boolean grounding, MaintenanceStatus status,
                             String reportedByPilot, String certifiedByEngineer, String actionTaken,
                             Instant reportedAt, Instant closedAt) {
        this.id = id;
        this.aircraftId = aircraftId;
        this.aircraftRegistration = aircraftRegistration;
        this.aircraftModel = aircraftModel;
        this.logNumber = logNumber;
        this.logType = logType;
        this.title = title;
        this.description = description;
        this.melCategory = melCategory;
        this.grounding = grounding;
        this.status = status;
        this.reportedByPilot = reportedByPilot;
        this.certifiedByEngineer = certifiedByEngineer;
        this.actionTaken = actionTaken;
        this.reportedAt = reportedAt;
        this.closedAt = closedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
    }

    public String getAircraftRegistration() {
        return aircraftRegistration;
    }

    public void setAircraftRegistration(String aircraftRegistration) {
        this.aircraftRegistration = aircraftRegistration;
    }

    public String getAircraftModel() {
        return aircraftModel;
    }

    public void setAircraftModel(String aircraftModel) {
        this.aircraftModel = aircraftModel;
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
