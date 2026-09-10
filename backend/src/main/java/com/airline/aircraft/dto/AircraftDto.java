package com.airline.aircraft.dto;

import com.airline.aircraft.enums.AircraftStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AircraftDto {

    private Long id;
    private Long airlineId;
    private String airlineName;
    private String airlineIata;
    private Long modelId;
    private String modelName;
    private Integer seatingCapacity;
    private String registrationNumber;
    private AircraftStatus status;
    private LocalDate manufactureDate;
    private BigDecimal totalFlightHours;
    private int configuredSeatsCount;

    public AircraftDto() {
    }

    public AircraftDto(Long id, Long airlineId, String airlineName, String airlineIata,
                       Long modelId, String modelName, Integer seatingCapacity,
                       String registrationNumber, AircraftStatus status,
                       LocalDate manufactureDate, BigDecimal totalFlightHours, int configuredSeatsCount) {
        this.id = id;
        this.airlineId = airlineId;
        this.airlineName = airlineName;
        this.airlineIata = airlineIata;
        this.modelId = modelId;
        this.modelName = modelName;
        this.seatingCapacity = seatingCapacity;
        this.registrationNumber = registrationNumber;
        this.status = status;
        this.manufactureDate = manufactureDate;
        this.totalFlightHours = totalFlightHours;
        this.configuredSeatsCount = configuredSeatsCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAirlineId() {
        return airlineId;
    }

    public void setAirlineId(Long airlineId) {
        this.airlineId = airlineId;
    }

    public String getAirlineName() {
        return airlineName;
    }

    public void setAirlineName(String airlineName) {
        this.airlineName = airlineName;
    }

    public String getAirlineIata() {
        return airlineIata;
    }

    public void setAirlineIata(String airlineIata) {
        this.airlineIata = airlineIata;
    }

    public Long getModelId() {
        return modelId;
    }

    public void setModelId(Long modelId) {
        this.modelId = modelId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Integer getSeatingCapacity() {
        return seatingCapacity;
    }

    public void setSeatingCapacity(Integer seatingCapacity) {
        this.seatingCapacity = seatingCapacity;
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

    public BigDecimal getTotalFlightHours() {
        return totalFlightHours;
    }

    public void setTotalFlightHours(BigDecimal totalFlightHours) {
        this.totalFlightHours = totalFlightHours;
    }

    public int getConfiguredSeatsCount() {
        return configuredSeatsCount;
    }

    public void setConfiguredSeatsCount(int configuredSeatsCount) {
        this.configuredSeatsCount = configuredSeatsCount;
    }
}
