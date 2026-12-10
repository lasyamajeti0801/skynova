package com.airline.airport.entity;

import com.airline.airport.enums.GateStatus;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Gate entity representing boarding gates equipped with conflict prevention and flight scheduling hooks.
 */
@Entity
@Table(
        name = "gates",
        uniqueConstraints = @UniqueConstraint(columnNames = {"terminal_id", "gate_number"})
)
public class Gate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id", nullable = false)
    private Terminal terminal;

    @Column(name = "gate_number", nullable = false, length = 10)
    private String gateNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private GateStatus status = GateStatus.AVAILABLE;

    public Gate() {
    }

    public Gate(Terminal terminal, String gateNumber, GateStatus status) {
        this.terminal = terminal;
        this.gateNumber = gateNumber;
        this.status = status != null ? status : GateStatus.AVAILABLE;
    }

    public Terminal getTerminal() {
        return terminal;
    }

    public void setTerminal(Terminal terminal) {
        this.terminal = terminal;
    }

    public String getGateNumber() {
        return gateNumber;
    }

    public void setGateNumber(String gateNumber) {
        this.gateNumber = gateNumber;
    }

    public GateStatus getStatus() {
        return status;
    }

    public void setStatus(GateStatus status) {
        this.status = status;
    }
}
