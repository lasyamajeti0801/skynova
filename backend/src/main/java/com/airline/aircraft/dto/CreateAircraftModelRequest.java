package com.airline.aircraft.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateAircraftModelRequest {

    @NotBlank(message = "Model name is required")
    @Size(max = 60, message = "Model name cannot exceed 60 characters")
    private String modelName;

    @NotBlank(message = "Manufacturer is required")
    @Size(max = 60, message = "Manufacturer cannot exceed 60 characters")
    private String manufacturer;

    @NotNull(message = "Seating capacity is required")
    @Min(value = 10, message = "Seating capacity must be at least 10")
    private Integer seatingCapacity;

    @NotNull(message = "Maximum range is required")
    @Min(value = 500, message = "Range must be at least 500 km")
    private Integer maxRangeKm;

    @NotNull(message = "Cruising speed is required")
    @Min(value = 300, message = "Cruising speed must be at least 300 km/h")
    private Integer cruisingSpeedKmh;

    public CreateAircraftModelRequest() {
    }

    public CreateAircraftModelRequest(String modelName, String manufacturer, Integer seatingCapacity, Integer maxRangeKm, Integer cruisingSpeedKmh) {
        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.seatingCapacity = seatingCapacity;
        this.maxRangeKm = maxRangeKm;
        this.cruisingSpeedKmh = cruisingSpeedKmh;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public Integer getSeatingCapacity() {
        return seatingCapacity;
    }

    public void setSeatingCapacity(Integer seatingCapacity) {
        this.seatingCapacity = seatingCapacity;
    }

    public Integer getMaxRangeKm() {
        return maxRangeKm;
    }

    public void setMaxRangeKm(Integer maxRangeKm) {
        this.maxRangeKm = maxRangeKm;
    }

    public Integer getCruisingSpeedKmh() {
        return cruisingSpeedKmh;
    }

    public void setCruisingSpeedKmh(Integer cruisingSpeedKmh) {
        this.cruisingSpeedKmh = cruisingSpeedKmh;
    }
}
