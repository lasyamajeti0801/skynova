package com.airline.aircraft.dto;

public class AircraftModelDto {

    private Long id;
    private String modelName;
    private String manufacturer;
    private Integer seatingCapacity;
    private Integer maxRangeKm;
    private Integer cruisingSpeedKmh;

    public AircraftModelDto() {
    }

    public AircraftModelDto(Long id, String modelName, String manufacturer, Integer seatingCapacity, Integer maxRangeKm, Integer cruisingSpeedKmh) {
        this.id = id;
        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.seatingCapacity = seatingCapacity;
        this.maxRangeKm = maxRangeKm;
        this.cruisingSpeedKmh = cruisingSpeedKmh;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
