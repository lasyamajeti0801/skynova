package com.airline.baggage.dto;

import com.airline.baggage.enums.BaggageStatus;
import com.airline.baggage.enums.CargoCompartment;

import java.math.BigDecimal;
import java.time.Instant;

public class BaggageItemDto {

    private Long id;
    private String tagNumber;
    private Long passengerId;
    private String passengerName;
    private String pnr;
    private Long flightId;
    private String flightNumber;
    private BigDecimal weightKg;
    private BaggageStatus status;
    private CargoCompartment cargoCompartment;
    private String rfidEpc;
    private String destinationCarousel;
    private Instant lastScannedAt;
    private String lastScannedLocation;

    public BaggageItemDto() {
    }

    public BaggageItemDto(Long id, String tagNumber, Long passengerId, String passengerName,
                          String pnr, Long flightId, String flightNumber, BigDecimal weightKg,
                          BaggageStatus status, CargoCompartment cargoCompartment, String rfidEpc,
                          String destinationCarousel, Instant lastScannedAt, String lastScannedLocation) {
        this.id = id;
        this.tagNumber = tagNumber;
        this.passengerId = passengerId;
        this.passengerName = passengerName;
        this.pnr = pnr;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.weightKg = weightKg;
        this.status = status;
        this.cargoCompartment = cargoCompartment;
        this.rfidEpc = rfidEpc;
        this.destinationCarousel = destinationCarousel;
        this.lastScannedAt = lastScannedAt;
        this.lastScannedLocation = lastScannedLocation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTagNumber() {
        return tagNumber;
    }

    public void setTagNumber(String tagNumber) {
        this.tagNumber = tagNumber;
    }

    public Long getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(Long passengerId) {
        this.passengerId = passengerId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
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

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public BaggageStatus getStatus() {
        return status;
    }

    public void setStatus(BaggageStatus status) {
        this.status = status;
    }

    public CargoCompartment getCargoCompartment() {
        return cargoCompartment;
    }

    public void setCargoCompartment(CargoCompartment cargoCompartment) {
        this.cargoCompartment = cargoCompartment;
    }

    public String getRfidEpc() {
        return rfidEpc;
    }

    public void setRfidEpc(String rfidEpc) {
        this.rfidEpc = rfidEpc;
    }

    public String getDestinationCarousel() {
        return destinationCarousel;
    }

    public void setDestinationCarousel(String destinationCarousel) {
        this.destinationCarousel = destinationCarousel;
    }

    public Instant getLastScannedAt() {
        return lastScannedAt;
    }

    public void setLastScannedAt(Instant lastScannedAt) {
        this.lastScannedAt = lastScannedAt;
    }

    public String getLastScannedLocation() {
        return lastScannedLocation;
    }

    public void setLastScannedLocation(String lastScannedLocation) {
        this.lastScannedLocation = lastScannedLocation;
    }
}
