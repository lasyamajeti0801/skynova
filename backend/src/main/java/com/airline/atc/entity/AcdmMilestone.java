package com.airline.atc.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "acdm_milestones")
public class AcdmMilestone extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", unique = true, nullable = false)
    private Flight flight;

    @Column(name = "sobt", nullable = false)
    private Instant sobt;

    @Column(name = "eobt")
    private Instant eobt;

    @Column(name = "tobt")
    private Instant tobt;

    @Column(name = "tsat")
    private Instant tsat;

    @Column(name = "ttot")
    private Instant ttot;

    @Column(name = "asat")
    private Instant asat;

    @Column(name = "aobt")
    private Instant aobt;

    @Column(name = "atot")
    private Instant atot;

    @Column(name = "taxi_out_duration_minutes")
    private int taxiOutDurationMinutes = 15;

    @Column(name = "deicing_required")
    private boolean deicingRequired = false;

    public AcdmMilestone() {
    }

    public AcdmMilestone(Flight flight, Instant sobt) {
        this.flight = flight;
        this.sobt = sobt;
        this.eobt = sobt;
        this.tobt = sobt;
        this.tsat = sobt.plusSeconds(300); // 5 min buffer
        this.ttot = sobt.plusSeconds(900); // 15 min taxi
        this.taxiOutDurationMinutes = 15;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public Instant getSobt() {
        return sobt;
    }

    public void setSobt(Instant sobt) {
        this.sobt = sobt;
    }

    public Instant getEobt() {
        return eobt;
    }

    public void setEobt(Instant eobt) {
        this.eobt = eobt;
    }

    public Instant getTobt() {
        return tobt;
    }

    public void setTobt(Instant tobt) {
        this.tobt = tobt;
    }

    public Instant getTsat() {
        return tsat;
    }

    public void setTsat(Instant tsat) {
        this.tsat = tsat;
    }

    public Instant getTtot() {
        return ttot;
    }

    public void setTtot(Instant ttot) {
        this.ttot = ttot;
    }

    public Instant getAsat() {
        return asat;
    }

    public void setAsat(Instant asat) {
        this.asat = asat;
    }

    public Instant getAobt() {
        return aobt;
    }

    public void setAobt(Instant aobt) {
        this.aobt = aobt;
    }

    public Instant getAtot() {
        return atot;
    }

    public void setAtot(Instant atot) {
        this.atot = atot;
    }

    public int getTaxiOutDurationMinutes() {
        return taxiOutDurationMinutes;
    }

    public void setTaxiOutDurationMinutes(int taxiOutDurationMinutes) {
        this.taxiOutDurationMinutes = taxiOutDurationMinutes;
    }

    public boolean isDeicingRequired() {
        return deicingRequired;
    }

    public void setDeicingRequired(boolean deicingRequired) {
        this.deicingRequired = deicingRequired;
    }
}
