package com.airline.atc.dto;

import java.time.Instant;

public class AcdmMilestoneDto {

    private Long id;
    private Long flightId;
    private String flightNumber;
    private Instant sobt;
    private Instant eobt;
    private Instant tobt;
    private Instant tsat;
    private Instant ttot;
    private Instant asat;
    private Instant aobt;
    private Instant atot;
    private int taxiOutDurationMinutes;
    private boolean deicingRequired;

    public AcdmMilestoneDto() {
    }

    public AcdmMilestoneDto(Long id, Long flightId, String flightNumber, Instant sobt,
                            Instant eobt, Instant tobt, Instant tsat, Instant ttot,
                            Instant asat, Instant aobt, Instant atot,
                            int taxiOutDurationMinutes, boolean deicingRequired) {
        this.id = id;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.sobt = sobt;
        this.eobt = eobt;
        this.tobt = tobt;
        this.tsat = tsat;
        this.ttot = ttot;
        this.asat = asat;
        this.aobt = aobt;
        this.atot = atot;
        this.taxiOutDurationMinutes = taxiOutDurationMinutes;
        this.deicingRequired = deicingRequired;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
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
