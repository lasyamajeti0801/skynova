package com.airline.atc.dto;

import java.time.Instant;

public class UpdateAcdmRequest {

    private Instant tobt;
    private Instant tsat;
    private Instant ttot;
    private Instant asat;
    private Instant aobt;
    private Instant atot;
    private Integer taxiOutDurationMinutes;
    private Boolean deicingRequired;

    public UpdateAcdmRequest() {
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

    public Integer getTaxiOutDurationMinutes() {
        return taxiOutDurationMinutes;
    }

    public void setTaxiOutDurationMinutes(Integer taxiOutDurationMinutes) {
        this.taxiOutDurationMinutes = taxiOutDurationMinutes;
    }

    public Boolean getDeicingRequired() {
        return deicingRequired;
    }

    public void setDeicingRequired(Boolean deicingRequired) {
        this.deicingRequired = deicingRequired;
    }
}
