package com.airline.maintenance.dto;

import com.airline.maintenance.enums.MaintenanceLogType;
import com.airline.maintenance.enums.MelCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateMaintenanceLogRequest {

    @NotNull(message = "Aircraft ID is required")
    private Long aircraftId;

    @NotNull(message = "Maintenance log type is required")
    private MaintenanceLogType logType;

    @NotBlank(message = "Log title is required")
    private String title;

    @NotBlank(message = "Log description is required")
    private String description;

    private MelCategory melCategory = MelCategory.NONE;
    private boolean grounding = false;
    private String reportedByPilot;

    public CreateMaintenanceLogRequest() {
    }

    public CreateMaintenanceLogRequest(Long aircraftId, MaintenanceLogType logType, String title,
                                       String description, MelCategory melCategory, boolean grounding,
                                       String reportedByPilot) {
        this.aircraftId = aircraftId;
        this.logType = logType;
        this.title = title;
        this.description = description;
        this.melCategory = melCategory != null ? melCategory : MelCategory.NONE;
        this.grounding = grounding;
        this.reportedByPilot = reportedByPilot;
    }

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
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

    public String getReportedByPilot() {
        return reportedByPilot;
    }

    public void setReportedByPilot(String reportedByPilot) {
        this.reportedByPilot = reportedByPilot;
    }
}
