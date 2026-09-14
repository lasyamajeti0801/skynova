package com.airline.flight.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.flight.enums.FlightStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Historical audit log of flight status state transitions for ops forensics.
 */
@Entity
@Table(name = "flight_status_events")
public class FlightStatusEvent extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 20)
    private FlightStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 20)
    private FlightStatus toStatus;

    @Column(name = "changed_by", length = 120)
    private String changedBy;

    @Column(name = "remarks", length = 255)
    private String remarks;

    public FlightStatusEvent() {
    }

    public FlightStatusEvent(Flight flight, FlightStatus fromStatus, FlightStatus toStatus, String changedBy, String remarks) {
        this.flight = flight;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.remarks = remarks;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public FlightStatus getFromStatus() {
        return fromStatus;
    }

    public void setFromStatus(FlightStatus fromStatus) {
        this.fromStatus = fromStatus;
    }

    public FlightStatus getToStatus() {
        return toStatus;
    }

    public void setToStatus(FlightStatus toStatus) {
        this.toStatus = toStatus;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
