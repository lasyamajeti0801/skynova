package com.airline.booking.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class LockSeatResponse {

    private boolean success;
    private Long seatId;
    private String seatNumber;
    private Instant lockExpirationTime;
    private BigDecimal seatPrice;
    private String message;

    public LockSeatResponse() {
    }

    public LockSeatResponse(boolean success, Long seatId, String seatNumber,
                            Instant lockExpirationTime, BigDecimal seatPrice, String message) {
        this.success = success;
        this.seatId = seatId;
        this.seatNumber = seatNumber;
        this.lockExpirationTime = lockExpirationTime;
        this.seatPrice = seatPrice;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public Instant getLockExpirationTime() {
        return lockExpirationTime;
    }

    public void setLockExpirationTime(Instant lockExpirationTime) {
        this.lockExpirationTime = lockExpirationTime;
    }

    public BigDecimal getSeatPrice() {
        return seatPrice;
    }

    public void setSeatPrice(BigDecimal seatPrice) {
        this.seatPrice = seatPrice;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
