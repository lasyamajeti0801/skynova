package com.airline.brs.dto;

import com.airline.brs.enums.BrsCheckpointType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RecordBaggageScanRequest {

    @NotNull(message = "Baggage ID is required")
    private Long baggageId;

    @NotNull(message = "Tracking checkpoint is required")
    private BrsCheckpointType trackingCheckpoint;

    @NotBlank(message = "Scanner device ID is required")
    private String scannerDeviceId;

    @NotBlank(message = "Location reference is required")
    private String locationRef;

    private boolean isSecurityCleared = true;

    public RecordBaggageScanRequest() {
    }

    public RecordBaggageScanRequest(Long baggageId, BrsCheckpointType trackingCheckpoint,
                                   String scannerDeviceId, String locationRef,
                                   boolean isSecurityCleared) {
        this.baggageId = baggageId;
        this.trackingCheckpoint = trackingCheckpoint;
        this.scannerDeviceId = scannerDeviceId;
        this.locationRef = locationRef;
        this.isSecurityCleared = isSecurityCleared;
    }

    public Long getBaggageId() {
        return baggageId;
    }

    public void setBaggageId(Long baggageId) {
        this.baggageId = baggageId;
    }

    public BrsCheckpointType getTrackingCheckpoint() {
        return trackingCheckpoint;
    }

    public void setTrackingCheckpoint(BrsCheckpointType trackingCheckpoint) {
        this.trackingCheckpoint = trackingCheckpoint;
    }

    public String getScannerDeviceId() {
        return scannerDeviceId;
    }

    public void setScannerDeviceId(String scannerDeviceId) {
        this.scannerDeviceId = scannerDeviceId;
    }

    public String getLocationRef() {
        return locationRef;
    }

    public void setLocationRef(String locationRef) {
        this.locationRef = locationRef;
    }

    public boolean isSecurityCleared() {
        return isSecurityCleared;
    }

    public void setSecurityCleared(boolean securityCleared) {
        isSecurityCleared = securityCleared;
    }
}
