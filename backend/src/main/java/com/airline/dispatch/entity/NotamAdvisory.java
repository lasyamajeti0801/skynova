package com.airline.dispatch.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.dispatch.enums.NotamSeverity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "notam_advisories")
public class NotamAdvisory extends BaseEntity {

    @Column(name = "notam_key", nullable = false, unique = true, length = 20)
    private String notamKey;

    @Column(name = "airport_iata", nullable = false, length = 5)
    private String airportIata;

    @Column(name = "q_code", length = 10)
    private String qCode;

    @Column(name = "subject", nullable = false, length = 100)
    private String subject;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "effective_from", nullable = false)
    private Instant effectiveFrom;

    @Column(name = "effective_to", nullable = false)
    private Instant effectiveTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private NotamSeverity severity = NotamSeverity.MEDIUM;

    public NotamAdvisory() {
    }

    public NotamAdvisory(String notamKey, String airportIata, String qCode,
                         String subject, String description, Instant effectiveFrom,
                         Instant effectiveTo, NotamSeverity severity) {
        this.notamKey = notamKey;
        this.airportIata = airportIata;
        this.qCode = qCode;
        this.subject = subject;
        this.description = description;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.severity = severity != null ? severity : NotamSeverity.MEDIUM;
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
