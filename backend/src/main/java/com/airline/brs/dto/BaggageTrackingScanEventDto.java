package com.airline.brs.dto;

import com.airline.brs.enums.BrsCheckpointType;

import java.time.Instant;

public class BaggageTrackingScanEventDto {

    private Long id;
    private Long baggageId;
    private String tagNumber;
    private BrsCheckpointType trackingCheckpoint;
    private String checkpointDescription;
    private String scannerDeviceId;
    private Instant scanTimestamp;
    private String locationRef;
    private boolean isSecurityCleared;

    public BaggageTrackingScanEventDto() {
    }

    public BaggageTrackingScanEventDto(Long id, Long baggageId, String tagNumber,
                                      BrsCheckpointType trackingCheckpoint,
                                      String checkpointDescription, String scannerDeviceId,
                                      Instant scanTimestamp, String locationRef,
                                      boolean isSecurityCleared) {
        this.id = id;
        this.baggageId = baggageId;
        this.tagNumber = tagNumber;
        this.trackingCheckpoint = trackingCheckpoint;
        this.checkpointDescription = checkpointDescription;
        this.scannerDeviceId = scannerDeviceId;
        this.scanTimestamp = scanTimestamp;
        this.locationRef = locationRef;
        this.isSecurityCleared = isSecurityCleared;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBaggageId() {
        return baggageId;
    }

    public void setBaggageId(Long baggageId) {
        this.baggageId = baggageId;
    }

    public String getTagNumber() {
        return tagNumber;
    }

    public void setTagNumber(String tagNumber) {
        this.tagNumber = tagNumber;
    }

    public BrsCheckpointType getTrackingCheckpoint() {
        return trackingCheckpoint;
    }

    public void setTrackingCheckpoint(BrsCheckpointType trackingCheckpoint) {
        this.trackingCheckpoint = trackingCheckpoint;
    }

    public String getCheckpointDescription() {
        return checkpointDescription;
    }

    public void setCheckpointDescription(String checkpointDescription) {
        this.checkpointDescription = checkpointDescription;
    }

    public String getScannerDeviceId() {
        return scannerDeviceId;
    }

    public void setScannerDeviceId(String scannerDeviceId) {
        this.scannerDeviceId = scannerDeviceId;
    }

    public Instant getScanTimestamp() {
        return scanTimestamp;
    }

    public void setScanTimestamp(Instant scanTimestamp) {
        this.scanTimestamp = scanTimestamp;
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
