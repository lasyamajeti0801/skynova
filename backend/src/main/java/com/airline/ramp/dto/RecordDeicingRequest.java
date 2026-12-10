package com.airline.ramp.dto;

import com.airline.ramp.enums.DeicingFluidType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RecordDeicingRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotBlank(message = "Deice bay is required")
    private String deiceBay;

    @NotNull(message = "Fluid type is required")
    private DeicingFluidType fluidType;

    private String fluidMixRatio = "50/50";

    private int holdoverTimeMinutes = 45;

    @NotBlank(message = "Technician signature is required")
    private String technicianSignature;

    public RecordDeicingRequest() {
    }

    public RecordDeicingRequest(Long flightId, String deiceBay, DeicingFluidType fluidType,
                                String fluidMixRatio, int holdoverTimeMinutes,
                                String technicianSignature) {
        this.flightId = flightId;
        this.deiceBay = deiceBay;
        this.fluidType = fluidType;
        this.fluidMixRatio = fluidMixRatio != null ? fluidMixRatio : "50/50";
        this.holdoverTimeMinutes = holdoverTimeMinutes;
        this.technicianSignature = technicianSignature;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getDeiceBay() {
        return deiceBay;
    }

    public void setDeiceBay(String deiceBay) {
        this.deiceBay = deiceBay;
    }

    public DeicingFluidType getFluidType() {
        return fluidType;
    }

    public void setFluidType(DeicingFluidType fluidType) {
        this.fluidType = fluidType;
    }

    public String getFluidMixRatio() {
        return fluidMixRatio;
    }

    public void setFluidMixRatio(String fluidMixRatio) {
        this.fluidMixRatio = fluidMixRatio;
    }

    public int getHoldoverTimeMinutes() {
        return holdoverTimeMinutes;
    }

    public void setHoldoverTimeMinutes(int holdoverTimeMinutes) {
        this.holdoverTimeMinutes = holdoverTimeMinutes;
    }

    public String getTechnicianSignature() {
        return technicianSignature;
    }

    public void setTechnicianSignature(String technicianSignature) {
        this.technicianSignature = technicianSignature;
    }
}
