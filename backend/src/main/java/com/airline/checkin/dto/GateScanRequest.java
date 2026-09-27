package com.airline.checkin.dto;

import jakarta.validation.constraints.NotBlank;

public class GateScanRequest {

    @NotBlank(message = "Barcode payload data is required")
    private String barcodePayload;

    private Long gateId;
    private String scannedBy;

    public GateScanRequest() {
    }

    public GateScanRequest(String barcodePayload, Long gateId, String scannedBy) {
        this.barcodePayload = barcodePayload;
        this.gateId = gateId;
        this.scannedBy = scannedBy;
    }

    public String getBarcodePayload() {
        return barcodePayload;
    }

    public void setBarcodePayload(String barcodePayload) {
        this.barcodePayload = barcodePayload;
    }

    public Long getGateId() {
        return gateId;
    }

    public void setGateId(Long gateId) {
        this.gateId = gateId;
    }

    public String getScannedBy() {
        return scannedBy;
    }

    public void setScannedBy(String scannedBy) {
        this.scannedBy = scannedBy;
    }
}
