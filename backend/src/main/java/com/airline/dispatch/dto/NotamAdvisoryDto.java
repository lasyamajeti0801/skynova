package com.airline.dispatch.dto;

import com.airline.dispatch.enums.NotamSeverity;

import java.time.Instant;

public class NotamAdvisoryDto {

    private Long id;
    private String notamKey;
    private String airportIata;
    private String qCode;
    private String subject;
    private String description;
    private Instant effectiveFrom;
    private Instant effectiveTo;
    private NotamSeverity severity;

    public NotamAdvisoryDto() {
    }

    public NotamAdvisoryDto(Long id, String notamKey, String airportIata,
                            String qCode, String subject, String description,
                            Instant effectiveFrom, Instant effectiveTo,
                            NotamSeverity severity) {
        this.id = id;
        this.notamKey = notamKey;
        this.airportIata = airportIata;
        this.qCode = qCode;
        this.subject = subject;
        this.description = description;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.severity = severity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNotamKey() {
        return notamKey;
    }

    public void setNotamKey(String notamKey) {
        this.notamKey = notamKey;
    }

    public String getAirportIata() {
        return airportIata;
    }

    public void setAirportIata(String airportIata) {
        this.airportIata = airportIata;
    }

    public String getQCode() {
        return qCode;
    }

    public void setQCode(String qCode) {
        this.qCode = qCode;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(Instant effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }

    public Instant getEffectiveTo() {
        return effectiveTo;
    }

    public void setEffectiveTo(Instant effectiveTo) {
        this.effectiveTo = effectiveTo;
    }

    public NotamSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(NotamSeverity severity) {
        this.severity = severity;
    }
}
