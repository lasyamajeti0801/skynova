package com.airline.maintenance.dto;

import java.util.List;

public class AirworthinessCheckResultDto {

    private Long aircraftId;
    private String registrationNumber;
    private String modelName;
    private boolean airworthy;
    private long activeGroundingLogCount;
    private long openLogCount;
    private List<MaintenanceLogDto> activeGroundingLogs;

    public AirworthinessCheckResultDto() {
    }

    public AirworthinessCheckResultDto(Long aircraftId, String registrationNumber, String modelName,
                                       boolean airworthy, long activeGroundingLogCount,
                                       long openLogCount, List<MaintenanceLogDto> activeGroundingLogs) {
        this.aircraftId = aircraftId;
        this.registrationNumber = registrationNumber;
        this.modelName = modelName;
        this.airworthy = airworthy;
        this.activeGroundingLogCount = activeGroundingLogCount;
        this.openLogCount = openLogCount;
        this.activeGroundingLogs = activeGroundingLogs;
    }

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public boolean isAirworthy() {
        return airworthy;
    }

    public void setAirworthy(boolean airworthy) {
        this.airworthy = airworthy;
    }

    public long getActiveGroundingLogCount() {
        return activeGroundingLogCount;
    }

    public void setActiveGroundingLogCount(long activeGroundingLogCount) {
        this.activeGroundingLogCount = activeGroundingLogCount;
    }

    public long getOpenLogCount() {
        return openLogCount;
    }

    public void setOpenLogCount(long openLogCount) {
        this.openLogCount = openLogCount;
    }

    public List<MaintenanceLogDto> getActiveGroundingLogs() {
        return activeGroundingLogs;
    }

    public void setActiveGroundingLogs(List<MaintenanceLogDto> activeGroundingLogs) {
        this.activeGroundingLogs = activeGroundingLogs;
    }
}
