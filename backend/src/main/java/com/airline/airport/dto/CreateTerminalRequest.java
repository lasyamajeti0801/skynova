package com.airline.airport.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateTerminalRequest {

    @NotNull(message = "Airport ID is required")
    private Long airportId;

    @NotBlank(message = "Terminal name is required")
    @Size(max = 50, message = "Terminal name cannot exceed 50 characters")
    private String name;

    @Size(max = 255, message = "Description cannot exceed 255 characters")
    private String description;

    public CreateTerminalRequest() {
    }

    public CreateTerminalRequest(Long airportId, String name, String description) {
        this.airportId = airportId;
        this.name = name;
        this.description = description;
    }

    public Long getAirportId() {
        return airportId;
    }

    public void setAirportId(Long airportId) {
        this.airportId = airportId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
