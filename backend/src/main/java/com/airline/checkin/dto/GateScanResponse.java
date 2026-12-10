package com.airline.checkin.dto;

import java.time.Instant;

public class GateScanResponse {

    private boolean success;
    private String passengerName;
    private String flightNumber;
    private String seatNumber;
    private int sequenceNumber;
    private String boardingGroup;
    private String status; // "BOARDED", "DUPLICATE_SCAN", "INVALID_FLIGHT", "REJECTED"
    private Instant scanTime;
    private String message;

    public GateScanResponse() {
    }

    public GateScanResponse(boolean success, String passengerName, String flightNumber,
                            String seatNumber, int sequenceNumber, String boardingGroup,
                            String status, Instant scanTime, String message) {
        this.success = success;
        this.passengerName = passengerName;
        this.flightNumber = flightNumber;
        this.seatNumber = seatNumber;
        this.sequenceNumber = sequenceNumber;
        this.boardingGroup = boardingGroup;
        this.status = status;
        this.scanTime = scanTime;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(int sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getBoardingGroup() {
        return boardingGroup;
    }

    public void setBoardingGroup(String boardingGroup) {
        this.boardingGroup = boardingGroup;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getScanTime() {
        return scanTime;
    }

    public void setScanTime(Instant scanTime) {
        this.scanTime = scanTime;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
