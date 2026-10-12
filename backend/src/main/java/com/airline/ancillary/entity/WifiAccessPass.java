package com.airline.ancillary.entity;

import com.airline.booking.entity.Booking;
import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "wifi_access_passes")
public class WifiAccessPass extends BaseEntity {

    @Column(name = "access_voucher_code", nullable = false, unique = true, length = 36)
    private String accessVoucherCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "plan_name", nullable = false, length = 50)
    private String planName;

    @Column(name = "device_limit", nullable = false)
    private int deviceLimit = 1;

    @Column(name = "bandwidth_mbps", nullable = false)
    private int bandwidthMbps = 25;

    @Column(name = "is_unlimited_streaming", nullable = false)
    private boolean isUnlimitedStreaming = false;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE";

    public WifiAccessPass() {
    }

    public WifiAccessPass(String accessVoucherCode, Booking booking, Flight flight,
                          String planName, int deviceLimit, int bandwidthMbps,
                          boolean isUnlimitedStreaming) {
        this.accessVoucherCode = accessVoucherCode;
        this.booking = booking;
        this.flight = flight;
        this.planName = planName;
        this.deviceLimit = deviceLimit;
        this.bandwidthMbps = bandwidthMbps;
        this.isUnlimitedStreaming = isUnlimitedStreaming;
        this.status = "ACTIVE";
    }

    public String getAccessVoucherCode() {
        return accessVoucherCode;
    }

    public void setAccessVoucherCode(String accessVoucherCode) {
        this.accessVoucherCode = accessVoucherCode;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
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
}
