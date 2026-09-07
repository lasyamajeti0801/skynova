package com.airline.airport.entity;

import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Scheduled runway maintenance window enforcing mandatory grounding or divert blackout rules.
 */
@Entity
@Table(name = "runway_maintenance_windows")
public class RunwayMaintenanceWindow extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "runway_id", nullable = false)
    private Runway runway;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Column(name = "reason", nullable = false, length = 255)
    private String reason;

    public RunwayMaintenanceWindow() {
    }

    public RunwayMaintenanceWindow(Runway runway, Instant startTime, Instant endTime, String reason) {
        this.runway = runway;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reason = reason;
    }

    public boolean overlapsWith(Instant testStart, Instant testEnd) {
        return !testStart.isAfter(this.endTime) && !testEnd.isBefore(this.startTime);
    }

    public Runway getRunway() {
        return runway;
    }

    public void setRunway(Runway runway) {
        this.runway = runway;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
