package com.airline.aircraft.entity;

import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Aircraft aerodynamic model blueprint defining capacity limits and operational range.
 */
@Entity
@Table(name = "aircraft_models")
public class AircraftModel extends BaseEntity {

    @Column(name = "model_name", nullable = false, unique = true, length = 60)
    private String modelName;

    @Column(name = "manufacturer", nullable = false, length = 60)
    private String manufacturer;

    @Column(name = "seating_capacity", nullable = false)
    private Integer seatingCapacity;

    @Column(name = "max_range_km", nullable = false)
    private Integer maxRangeKm;

    @Column(name = "cruising_speed_kmh", nullable = false)
    private Integer cruisingSpeedKmh;

    public AircraftModel() {
    }

    public AircraftModel(String modelName, String manufacturer, Integer seatingCapacity, Integer maxRangeKm, Integer cruisingSpeedKmh) {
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
