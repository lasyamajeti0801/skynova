package com.airline.airport.dto;

import com.airline.airport.enums.RunwayStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateRunwayRequest {

    @NotNull(message = "Airport ID is required")
    private Long airportId;

    @NotBlank(message = "Runway identifier is required")
    @Size(max = 10, message = "Runway identifier cannot exceed 10 characters (e.g. 04L/22R)")
    private String runwayIdentifier;

    @NotNull(message = "Length in meters is required")
    @Min(value = 500, message = "Runway length must be at least 500 meters")
    private Integer lengthMeters;

    private String surfaceType = "ASPHALT";

    private RunwayStatus status = RunwayStatus.OPERATIONAL;

    public CreateRunwayRequest() {
    }

    public CreateRunwayRequest(Long airportId, String runwayIdentifier, Integer lengthMeters, String surfaceType, RunwayStatus status) {
        this.airportId = airportId;
        this.runwayIdentifier = runwayIdentifier;
        this.lengthMeters = lengthMeters;
        this.surfaceType = surfaceType != null ? surfaceType : "ASPHALT";
        this.status = status != null ? status : RunwayStatus.OPERATIONAL;
    }

    public Long getAirportId() {
        return airportId;
    }

    public void setAirportId(Long airportId) {
        this.airportId = airportId;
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
}
