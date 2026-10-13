package com.airline.ancillary.dto;

import java.time.Instant;

public class WifiAccessPassDto {

    private Long id;
    private String accessVoucherCode;
    private Long bookingId;
    private Long flightId;
    private String flightNumber;
    private String planName;
    private int deviceLimit;
    private int bandwidthMbps;
    private boolean isUnlimitedStreaming;
    private String status;
    private Instant createdAt;

    public WifiAccessPassDto() {
    }

    public WifiAccessPassDto(Long id, String accessVoucherCode, Long bookingId,
                             Long flightId, String flightNumber, String planName,
                             int deviceLimit, int bandwidthMbps, boolean isUnlimitedStreaming,
                             String status, Instant createdAt) {
        this.id = id;
        this.accessVoucherCode = accessVoucherCode;
        this.bookingId = bookingId;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.planName = planName;
        this.deviceLimit = deviceLimit;
        this.bandwidthMbps = bandwidthMbps;
        this.isUnlimitedStreaming = isUnlimitedStreaming;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccessVoucherCode() {
        return accessVoucherCode;
    }

    public void setAccessVoucherCode(String accessVoucherCode) {
        this.accessVoucherCode = accessVoucherCode;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public int getDeviceLimit() {
        return deviceLimit;
    }

    public void setDeviceLimit(int deviceLimit) {
        this.deviceLimit = deviceLimit;
    }

    public int getBandwidthMbps() {
        return bandwidthMbps;
    }

    public void setBandwidthMbps(int bandwidthMbps) {
        this.bandwidthMbps = bandwidthMbps;
    }

    public boolean isUnlimitedStreaming() {
        return isUnlimitedStreaming;
    }

    public void setUnlimitedStreaming(boolean unlimitedStreaming) {
        isUnlimitedStreaming = unlimitedStreaming;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
