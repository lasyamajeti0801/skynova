package com.airline.baggage.entity;

import com.airline.baggage.enums.BaggageStatus;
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
@Table(name = "baggage_tracking_scans")
public class BaggageTrackingScan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "baggage_id", nullable = false)
    private BaggageItem baggage;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BaggageStatus status;

    @Column(name = "scanned_location", nullable = false, length = 100)
    private String scannedLocation;

    @Column(name = "scanned_by", length = 100)
    private String scannedBy;

    @Column(name = "scanned_at", nullable = false)
    private Instant scannedAt = Instant.now();

    @Column(name = "comments")
    private String comments;

    public BaggageTrackingScan() {
    }

    public BaggageTrackingScan(BaggageItem baggage, BaggageStatus status, String scannedLocation,
                               String scannedBy, String comments) {
        this.baggage = baggage;
        this.status = status;
        this.scannedLocation = scannedLocation;
        this.scannedBy = scannedBy;
        this.comments = comments;
        this.scannedAt = Instant.now();
    }

    public BaggageItem getBaggage() {
        return baggage;
    }

    public void setBaggage(BaggageItem baggage) {
        this.baggage = baggage;
    }

    public BaggageStatus getStatus() {
        return status;
    }

    public void setStatus(BaggageStatus status) {
        this.status = status;
    }

    public String getScannedLocation() {
        return scannedLocation;
    }

    public void setScannedLocation(String scannedLocation) {
        this.scannedLocation = scannedLocation;
    }

    public String getScannedBy() {
        return scannedBy;
    }

    public void setScannedBy(String scannedBy) {
        this.scannedBy = scannedBy;
    }

    public Instant getScannedAt() {
        return scannedAt;
    }

    public void setScannedAt(Instant scannedAt) {
        this.scannedAt = scannedAt;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
