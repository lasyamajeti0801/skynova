package com.airline.loyalty.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TransferPointsRequest {

    @NotBlank(message = "Recipient account number is required")
    private String recipientAccountNumber;

    @NotNull(message = "Points amount is required")
    @Min(value = 500, message = "Minimum transfer is 500 points")
    private Long points;

    public TransferPointsRequest() {
    }

    public TransferPointsRequest(String recipientAccountNumber, Long points) {
        this.recipientAccountNumber = recipientAccountNumber;
        this.points = points;
    }

    public String getRecipientAccountNumber() {
        return recipientAccountNumber;
    }

    public void setRecipientAccountNumber(String recipientAccountNumber) {
        this.recipientAccountNumber = recipientAccountNumber;
    }

    public Long getPoints() {
        return points;
    }

    public void setPoints(Long points) {
        this.points = points;
    }
}
