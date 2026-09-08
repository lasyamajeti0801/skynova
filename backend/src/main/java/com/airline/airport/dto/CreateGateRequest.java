package com.airline.airport.dto;

import com.airline.airport.enums.GateStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateGateRequest {

    @NotNull(message = "Terminal ID is required")
    private Long terminalId;

    @NotBlank(message = "Gate number is required")
    @Size(max = 10, message = "Gate number cannot exceed 10 characters")
    private String gateNumber;

    private GateStatus status = GateStatus.AVAILABLE;

    public CreateGateRequest() {
    }

    public CreateGateRequest(Long terminalId, String gateNumber, GateStatus status) {
        this.terminalId = terminalId;
        this.gateNumber = gateNumber;
        this.status = status != null ? status : GateStatus.AVAILABLE;
    }

    public Long getTerminalId() {
        return terminalId;
    }

    public void setTerminalId(Long terminalId) {
        this.terminalId = terminalId;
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
