package com.airline.aircraft.dto;

import com.airline.aircraft.enums.AircraftStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public class CreateAircraftRequest {

    @NotNull(message = "Airline ID is required")
    private Long airlineId;

    @NotNull(message = "Model ID is required")
    private Long modelId;

    @NotBlank(message = "Registration number is required")
    @Pattern(regexp = "^[A-Z0-9\\-]{3,20}$", message = "Registration number must follow standard ICAO format (e.g. N789SF, G-AGXA)")
    private String registrationNumber;

    private AircraftStatus status = AircraftStatus.AVAILABLE;

    @NotNull(message = "Manufacture date is required")
    @PastOrPresent(message = "Manufacture date cannot be in the future")
    private LocalDate manufactureDate;

    public CreateAircraftRequest() {
    }

    public CreateAircraftRequest(Long airlineId, Long modelId, String registrationNumber, AircraftStatus status, LocalDate manufactureDate) {
        this.airlineId = airlineId;
        this.modelId = modelId;
        this.registrationNumber = registrationNumber;
        this.status = status != null ? status : AircraftStatus.AVAILABLE;
        this.manufactureDate = manufactureDate;
    }

    public Long getAirlineId() {
        return airlineId;
    }

    public void setAirlineId(Long airlineId) {
        this.airlineId = airlineId;
    }

    public Long getModelId() {
        return modelId;
    }

    public void setModelId(Long modelId) {
        this.modelId = modelId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public AircraftStatus getStatus() {
        return status;
    }

    public void setStatus(AircraftStatus status) {
        this.status = status;
    }

    public LocalDate getManufactureDate() {
        return manufactureDate;
    }

    public void setManufactureDate(LocalDate manufactureDate) {
        this.manufactureDate = manufactureDate;
    }
}
