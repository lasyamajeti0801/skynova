package com.airline.brs.entity;

import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "security_screening_lanes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"airport_id", "lane_identifier"})
)
public class SecurityScreeningLane extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "lane_identifier", nullable = false, length = 30)
    private String laneIdentifier;

    @Column(name = "eds_scanner_model", nullable = false, length = 60)
    private String edsScannerModel;

    @Column(name = "screening_throughput_bags_per_hour", nullable = false)
    private int screeningThroughputBagsPerHour = 450;

    @Column(name = "is_operational", nullable = false)
    private boolean isOperational = true;

    public SecurityScreeningLane() {
    }

    public SecurityScreeningLane(Airport airport, String laneIdentifier, String edsScannerModel,
                                 int screeningThroughputBagsPerHour, boolean isOperational) {
        this.airport = airport;
        this.laneIdentifier = laneIdentifier;
        this.edsScannerModel = edsScannerModel;
        this.screeningThroughputBagsPerHour = screeningThroughputBagsPerHour;
        this.isOperational = isOperational;
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
    }

    public String getLaneIdentifier() {
        return laneIdentifier;
    }

    public void setLaneIdentifier(String laneIdentifier) {
        this.laneIdentifier = laneIdentifier;
    }

    public String getEdsScannerModel() {
        return edsScannerModel;
    }

    public void setEdsScannerModel(String edsScannerModel) {
        this.edsScannerModel = edsScannerModel;
    }

    public int getScreeningThroughputBagsPerHour() {
        return screeningThroughputBagsPerHour;
    }

    public void setScreeningThroughputBagsPerHour(int screeningThroughputBagsPerHour) {
        this.screeningThroughputBagsPerHour = screeningThroughputBagsPerHour;
    }

    public boolean isOperational() {
        return isOperational;
    }

    public void setOperational(boolean operational) {
        isOperational = operational;
    }
}
