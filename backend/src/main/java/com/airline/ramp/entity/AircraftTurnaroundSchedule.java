package com.airline.ramp.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import com.airline.ramp.enums.TurnaroundMilestoneStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "aircraft_turnaround_schedules")
public class AircraftTurnaroundSchedule extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "turnaround_target_minutes", nullable = false)
    private int turnaroundTargetMinutes = 45;

    @Column(name = "chocks_on_time")
    private Instant chocksOnTime;

    @Column(name = "chocks_off_time")
    private Instant chocksOffTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "debarkation_status", nullable = false, length = 20)
    private TurnaroundMilestoneStatus debarkationStatus = TurnaroundMilestoneStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "refueling_status", nullable = false, length = 20)
    private TurnaroundMilestoneStatus refuelingStatus = TurnaroundMilestoneStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "catering_status", nullable = false, length = 20)
    private TurnaroundMilestoneStatus cateringStatus = TurnaroundMilestoneStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "cleaning_status", nullable = false, length = 20)
    private TurnaroundMilestoneStatus cleaningStatus = TurnaroundMilestoneStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "baggage_cargo_status", nullable = false, length = 20)
    private TurnaroundMilestoneStatus baggageCargoStatus = TurnaroundMilestoneStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "boarding_status", nullable = false, length = 20)
    private TurnaroundMilestoneStatus boardingStatus = TurnaroundMilestoneStatus.PENDING;

    @Column(name = "critical_path_delay_reason")
    private String criticalPathDelayReason;

    public AircraftTurnaroundSchedule() {
    }

    public AircraftTurnaroundSchedule(Flight flight, int turnaroundTargetMinutes) {
        this.flight = flight;
        this.turnaroundTargetMinutes = turnaroundTargetMinutes;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public int getTurnaroundTargetMinutes() {
        return turnaroundTargetMinutes;
    }

    public void setTurnaroundTargetMinutes(int turnaroundTargetMinutes) {
        this.turnaroundTargetMinutes = turnaroundTargetMinutes;
    }

    public Instant getChocksOnTime() {
        return chocksOnTime;
    }

    public void setChocksOnTime(Instant chocksOnTime) {
        this.chocksOnTime = chocksOnTime;
    }

    public Instant getChocksOffTime() {
        return chocksOffTime;
    }

    public void setChocksOffTime(Instant chocksOffTime) {
        this.chocksOffTime = chocksOffTime;
    }

    public TurnaroundMilestoneStatus getDebarkationStatus() {
        return debarkationStatus;
    }

    public void setDebarkationStatus(TurnaroundMilestoneStatus debarkationStatus) {
        this.debarkationStatus = debarkationStatus;
    }

    public TurnaroundMilestoneStatus getRefuelingStatus() {
        return refuelingStatus;
    }

    public void setRefuelingStatus(TurnaroundMilestoneStatus refuelingStatus) {
        this.refuelingStatus = refuelingStatus;
    }

    public TurnaroundMilestoneStatus getCateringStatus() {
        return cateringStatus;
    }

    public void setCateringStatus(TurnaroundMilestoneStatus cateringStatus) {
        this.cateringStatus = cateringStatus;
    }

    public TurnaroundMilestoneStatus getCleaningStatus() {
        return cleaningStatus;
    }

    public void setCleaningStatus(TurnaroundMilestoneStatus cleaningStatus) {
        this.cleaningStatus = cleaningStatus;
    }

    public TurnaroundMilestoneStatus getBaggageCargoStatus() {
        return baggageCargoStatus;
    }

    public void setBaggageCargoStatus(TurnaroundMilestoneStatus baggageCargoStatus) {
        this.baggageCargoStatus = baggageCargoStatus;
    }

    public TurnaroundMilestoneStatus getBoardingStatus() {
        return boardingStatus;
    }

    public void setBoardingStatus(TurnaroundMilestoneStatus boardingStatus) {
        this.boardingStatus = boardingStatus;
    }

    public String getCriticalPathDelayReason() {
        return criticalPathDelayReason;
    }

    public void setCriticalPathDelayReason(String criticalPathDelayReason) {
        this.criticalPathDelayReason = criticalPathDelayReason;
    }
}
