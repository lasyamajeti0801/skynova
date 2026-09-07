package com.airline.airport.entity;

import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Physical check-in counter stationed in airport terminals.
 */
@Entity
@Table(
        name = "check_in_counters",
        uniqueConstraints = @UniqueConstraint(columnNames = {"terminal_id", "counter_number"})
)
public class CheckInCounter extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id", nullable = false)
    private Terminal terminal;

    @Column(name = "counter_number", nullable = false, length = 10)
    private String counterNumber;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "AVAILABLE";

    public CheckInCounter() {
    }

    public CheckInCounter(Terminal terminal, String counterNumber, String status) {
        this.terminal = terminal;
        this.counterNumber = counterNumber;
        this.status = status != null ? status : "AVAILABLE";
    }

    public Terminal getTerminal() {
        return terminal;
    }

    public void setTerminal(Terminal terminal) {
        this.terminal = terminal;
    }

    public String getCounterNumber() {
        return counterNumber;
    }

    public void setCounterNumber(String counterNumber) {
        this.counterNumber = counterNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
