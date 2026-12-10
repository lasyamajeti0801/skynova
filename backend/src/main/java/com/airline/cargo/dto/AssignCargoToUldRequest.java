package com.airline.cargo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class AssignCargoToUldRequest {

    @NotNull(message = "ULD ID is required")
    private Long uldId;

    @NotNull(message = "Air Waybill ID is required")
    private Long awbId;

    @Min(value = 1, message = "Loaded pieces must be at least 1")
    private int loadedPieces;

    @NotNull(message = "Loaded weight in kg is required")
    private BigDecimal loadedWeightKg;

    private String compartmentPosition;

    public AssignCargoToUldRequest() {
    }

    public AssignCargoToUldRequest(Long uldId, Long awbId, int loadedPieces,
                                  BigDecimal loadedWeightKg, String compartmentPosition) {
        this.uldId = uldId;
        this.awbId = awbId;
        this.loadedPieces = loadedPieces;
        this.loadedWeightKg = loadedWeightKg;
        this.compartmentPosition = compartmentPosition;
    }

    public Long getUldId() {
        return uldId;
    }

    public void setUldId(Long uldId) {
        this.uldId = uldId;
    }

    public Long getAwbId() {
        return awbId;
    }

    public void setAwbId(Long awbId) {
        this.awbId = awbId;
    }

    public int getLoadedPieces() {
        return loadedPieces;
    }

    public void setLoadedPieces(int loadedPieces) {
        this.loadedPieces = loadedPieces;
    }

    public BigDecimal getLoadedWeightKg() {
        return loadedWeightKg;
    }

    public void setLoadedWeightKg(BigDecimal loadedWeightKg) {
        this.loadedWeightKg = loadedWeightKg;
    }

    public String getCompartmentPosition() {
        return compartmentPosition;
    }

    public void setCompartmentPosition(String compartmentPosition) {
        this.compartmentPosition = compartmentPosition;
    }
}
