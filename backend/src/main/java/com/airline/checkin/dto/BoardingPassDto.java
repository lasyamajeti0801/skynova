package com.airline.checkin.dto;

import java.time.Instant;

public class BoardingPassDto {

    private Long id;
    private String boardingPassNumber;
    private String pnr;
    private String passengerName;
    private String flightNumber;
    private String airlineName;
    private String airlineIata;
    private String originIata;
    private String originCity;
    private String destinationIata;
    private String destinationCity;
    private String seatNumber;
    private String cabinClass;
    private int sequenceNumber;
    private String boardingGroup;
    private String gateNumber;
    private Instant scheduledDepartureTime;
    private Instant boardingTime;
    private Instant gateClosingTime;
    private String barcodeData;
    private String electronicTicketNumber;
    private int baggageCount;

    public BoardingPassDto() {
    }

    public BoardingPassDto(Long id, String boardingPassNumber, String pnr, String passengerName,
                           String flightNumber, String airlineName, String airlineIata,
                           String originIata, String originCity, String destinationIata,
                           String destinationCity, String seatNumber, String cabinClass,
                           int sequenceNumber, String boardingGroup, String gateNumber,
                           Instant scheduledDepartureTime, Instant boardingTime,
                           Instant gateClosingTime, String barcodeData,
                           String electronicTicketNumber, int baggageCount) {
        this.id = id;
        this.boardingPassNumber = boardingPassNumber;
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.flightNumber = flightNumber;
        this.airlineName = airlineName;
        this.airlineIata = airlineIata;
        this.originIata = originIata;
        this.originCity = originCity;
        this.destinationIata = destinationIata;
        this.destinationCity = destinationCity;
        this.seatNumber = seatNumber;
        this.cabinClass = cabinClass;
        this.sequenceNumber = sequenceNumber;
        this.boardingGroup = boardingGroup;
        this.gateNumber = gateNumber;
        this.scheduledDepartureTime = scheduledDepartureTime;
        this.boardingTime = boardingTime;
        this.gateClosingTime = gateClosingTime;
        this.barcodeData = barcodeData;
        this.electronicTicketNumber = electronicTicketNumber;
        this.baggageCount = baggageCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBoardingPassNumber() {
        return boardingPassNumber;
    }

    public void setBoardingPassNumber(String boardingPassNumber) {
        this.boardingPassNumber = boardingPassNumber;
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

    public String getAirlineName() {
        return airlineName;
    }

    public void setAirlineName(String airlineName) {
        this.airlineName = airlineName;
    }

    public String getAirlineIata() {
        return airlineIata;
    }

    public void setAirlineIata(String airlineIata) {
        this.airlineIata = airlineIata;
    }

    public String getOriginIata() {
        return originIata;
    }

    public void setOriginIata(String originIata) {
        this.originIata = originIata;
    }

    public String getOriginCity() {
        return originCity;
    }

    public void setOriginCity(String originCity) {
        this.originCity = originCity;
    }

    public String getDestinationIata() {
        return destinationIata;
    }

    public void setDestinationIata(String destinationIata) {
        this.destinationIata = destinationIata;
    }

    public String getDestinationCity() {
        return destinationCity;
    }

    public void setDestinationCity(String destinationCity) {
        this.destinationCity = destinationCity;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getCabinClass() {
        return cabinClass;
    }

    public void setCabinClass(String cabinClass) {
        this.cabinClass = cabinClass;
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

    public String getGateNumber() {
        return gateNumber;
    }

    public void setGateNumber(String gateNumber) {
        this.gateNumber = gateNumber;
    }

    public Instant getScheduledDepartureTime() {
        return scheduledDepartureTime;
    }

    public void setScheduledDepartureTime(Instant scheduledDepartureTime) {
        this.scheduledDepartureTime = scheduledDepartureTime;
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

    public String getBarcodeData() {
        return barcodeData;
    }

    public void setBarcodeData(String barcodeData) {
        this.barcodeData = barcodeData;
    }

    public String getElectronicTicketNumber() {
        return electronicTicketNumber;
    }

    public void setElectronicTicketNumber(String electronicTicketNumber) {
        this.electronicTicketNumber = electronicTicketNumber;
    }

    public int getBaggageCount() {
        return baggageCount;
    }

    public void setBaggageCount(int baggageCount) {
        this.baggageCount = baggageCount;
    }
}
