package com.airline.baggage.dto;

import com.airline.baggage.enums.PirClaimStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class UpdatePirStatusRequest {

    @NotNull(message = "Claim status is required")
    private PirClaimStatus status;

    private BigDecimal compensationAmount;
    private String comments;

    public UpdatePirStatusRequest() {
    }

    public UpdatePirStatusRequest(PirClaimStatus status, BigDecimal compensationAmount, String comments) {
        this.status = status;
        this.compensationAmount = compensationAmount;
        this.comments = comments;
    }

    public PirClaimStatus getStatus() {
        return status;
    }

    public void setStatus(PirClaimStatus status) {
        this.status = status;
    }

    public BigDecimal getCompensationAmount() {
        return compensationAmount;
    }

    public void setCompensationAmount(BigDecimal compensationAmount) {
        this.compensationAmount = compensationAmount;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
