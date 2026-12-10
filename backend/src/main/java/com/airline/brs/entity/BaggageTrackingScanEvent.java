package com.airline.brs.entity;

import com.airline.baggage.entity.BaggageItem;
import com.airline.brs.enums.BrsCheckpointType;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "baggage_tracking_scan_events")
public class BaggageTrackingScanEvent extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "baggage_id", nullable = false)
    private BaggageItem baggage;

    @Enumerated(EnumType.STRING)
    @Column(name = "tracking_checkpoint", nullable = false, length = 40)
    private BrsCheckpointType trackingCheckpoint;

    @Column(name = "scanner_device_id", nullable = false, length = 30)
    private String scannerDeviceId;

    @Column(name = "scan_timestamp", nullable = false)
    private Instant scanTimestamp = Instant.now();

    @Column(name = "location_ref", nullable = false, length = 100)
    private String locationRef;

    @Column(name = "is_security_cleared", nullable = false)
    private boolean isSecurityCleared = true;

    public BaggageTrackingScanEvent() {
    }

    public BaggageTrackingScanEvent(BaggageItem baggage, BrsCheckpointType trackingCheckpoint,
                                    String scannerDeviceId, Instant scanTimestamp,
                                    String locationRef, boolean isSecurityCleared) {
        this.baggage = baggage;
        this.trackingCheckpoint = trackingCheckpoint;
        this.scannerDeviceId = scannerDeviceId;
        this.scanTimestamp = scanTimestamp != null ? scanTimestamp : Instant.now();
        this.locationRef = locationRef;
        this.isSecurityCleared = isSecurityCleared;
    }

    public BaggageItem getBaggage() {
        return baggage;
    }

    public void setBaggage(BaggageItem baggage) {
        this.baggage = baggage;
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
