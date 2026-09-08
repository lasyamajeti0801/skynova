package com.airline.airport.dto;

import com.airline.airport.enums.RunwayStatus;

import java.util.List;

public class RunwayDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String runwayIdentifier;
    private Integer lengthMeters;
    private String surfaceType;
    private RunwayStatus status;
    private List<MaintenanceWindowDto> activeMaintenanceWindows;

    public RunwayDto() {
    }

    public RunwayDto(Long id, Long airportId, String airportIata, String runwayIdentifier,
                     Integer lengthMeters, String surfaceType, RunwayStatus status,
                     List<MaintenanceWindowDto> activeMaintenanceWindows) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.runwayIdentifier = runwayIdentifier;
        this.lengthMeters = lengthMeters;
        this.surfaceType = surfaceType;
        this.status = status;
        this.activeMaintenanceWindows = activeMaintenanceWindows;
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

    public List<MaintenanceWindowDto> getActiveMaintenanceWindows() {
        return activeMaintenanceWindows;
    }

    public void setActiveMaintenanceWindows(List<MaintenanceWindowDto> activeMaintenanceWindows) {
        this.activeMaintenanceWindows = activeMaintenanceWindows;
    }

    public static class MaintenanceWindowDto {
        private Long id;
        private String startTime;
        private String endTime;
        private String reason;

        public MaintenanceWindowDto() {
        }

        public MaintenanceWindowDto(Long id, String startTime, String endTime, String reason) {
            this.id = id;
            this.startTime = startTime;
            this.endTime = endTime;
            this.reason = reason;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
