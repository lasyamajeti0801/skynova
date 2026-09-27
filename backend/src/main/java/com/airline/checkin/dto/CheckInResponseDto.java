package com.airline.checkin.dto;

import java.time.Instant;

public class CheckInResponseDto {

    private Long checkInId;
    private String pnr;
    private String passengerName;
    private String flightNumber;
    private String originIata;
    private String destinationIata;
    private String seatNumber;
    private int sequenceNumber;
    private Long boardingPassId;
    private String boardingPassNumber;
    private String barcodePayload;
    private Instant boardingTime;
    private Instant gateClosingTime;
    private String gateNumber;
    private String boardingGroup;

    public CheckInResponseDto() {
    }

    public CheckInResponseDto(Long checkInId, String pnr, String passengerName, String flightNumber,
                              String originIata, String destinationIata, String seatNumber,
                              int sequenceNumber, Long boardingPassId, String boardingPassNumber,
                              String barcodePayload, Instant boardingTime, Instant gateClosingTime,
                              String gateNumber, String boardingGroup) {
        this.checkInId = checkInId;
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.flightNumber = flightNumber;
        this.originIata = originIata;
        this.destinationIata = destinationIata;
        this.seatNumber = seatNumber;
        this.sequenceNumber = sequenceNumber;
        this.boardingPassId = boardingPassId;
        this.boardingPassNumber = boardingPassNumber;
        this.barcodePayload = barcodePayload;
        this.boardingTime = boardingTime;
        this.gateClosingTime = gateClosingTime;
        this.gateNumber = gateNumber;
        this.boardingGroup = boardingGroup;
    }

    public Long getCheckInId() {
        return checkInId;
    }

    public void setCheckInId(Long checkInId) {
        this.checkInId = checkInId;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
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

    public String getOriginIata() {
        return originIata;
    }

    public void setOriginIata(String originIata) {
        this.originIata = originIata;
    }

    public String getDestinationIata() {
        return destinationIata;
    }

    public void setDestinationIata(String destinationIata) {
        this.destinationIata = destinationIata;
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

    public Long getBoardingPassId() {
        return boardingPassId;
    }

    public void setBoardingPassId(Long boardingPassId) {
        this.boardingPassId = boardingPassId;
    }

    public String getBoardingPassNumber() {
        return boardingPassNumber;
    }

    public void setBoardingPassNumber(String boardingPassNumber) {
        this.boardingPassNumber = boardingPassNumber;
    }

    public String getBarcodePayload() {
        return barcodePayload;
    }

    public void setBarcodePayload(String barcodePayload) {
        this.barcodePayload = barcodePayload;
    }

    public Instant getBoardingTime() {
        return boardingTime;
    }

    public void setBoardingTime(Instant boardingTime) {
        this.boardingTime = boardingTime;
    }

    public Instant getGateClosingTime() {
        return gateClosingTime;
    }

    public void setGateClosingTime(Instant gateClosingTime) {
        this.gateClosingTime = gateClosingTime;
    }

    public String getGateNumber() {
        return gateNumber;
    }

    public void setGateNumber(String gateNumber) {
        this.gateNumber = gateNumber;
    }

    public String getBoardingGroup() {
        return boardingGroup;
    }

    public void setBoardingGroup(String boardingGroup) {
        this.boardingGroup = boardingGroup;
    }
}
