package com.airline.baggage.dto;

import com.airline.baggage.enums.BaggageStatus;

import java.time.Instant;
import java.util.List;

public class BaggageTrackingDto {

    private BaggageItemDto baggage;
    private int currentStageIndex;
    private List<ScanEventDto> scanHistory;

    public BaggageTrackingDto() {
    }

    public BaggageTrackingDto(BaggageItemDto baggage, int currentStageIndex, List<ScanEventDto> scanHistory) {
        this.baggage = baggage;
        this.currentStageIndex = currentStageIndex;
        this.scanHistory = scanHistory;
    }

    public static class ScanEventDto {
        private Long id;
        private BaggageStatus status;
        private String scannedLocation;
        private String scannedBy;
        private Instant scannedAt;
        private String comments;

        public ScanEventDto() {
        }

        public ScanEventDto(Long id, BaggageStatus status, String scannedLocation,
                            String scannedBy, Instant scannedAt, String comments) {
            this.id = id;
            this.status = status;
            this.scannedLocation = scannedLocation;
            this.scannedBy = scannedBy;
            this.scannedAt = scannedAt;
            this.comments = comments;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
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

    public BaggageItemDto getBaggage() {
        return baggage;
    }

    public void setBaggage(BaggageItemDto baggage) {
        this.baggage = baggage;
    }

    public int getCurrentStageIndex() {
        return currentStageIndex;
    }

    public void setCurrentStageIndex(int currentStageIndex) {
        this.currentStageIndex = currentStageIndex;
    }

    public List<ScanEventDto> getScanHistory() {
        return scanHistory;
    }

    public void setScanHistory(List<ScanEventDto> scanHistory) {
        this.scanHistory = scanHistory;
    }
}
