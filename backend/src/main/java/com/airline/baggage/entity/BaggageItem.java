package com.airline.baggage.entity;

import com.airline.baggage.enums.BaggageStatus;
import com.airline.baggage.enums.CargoCompartment;
import com.airline.booking.entity.Passenger;
import com.airline.checkin.entity.CheckInRecord;
import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "baggage_items")
public class BaggageItem extends BaseEntity {

    @Column(name = "tag_number", nullable = false, unique = true, length = 10)
    private String tagNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passenger_id", nullable = false)
    private Passenger passenger;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "check_in_record_id")
    private CheckInRecord checkInRecord;

    @Column(name = "weight_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal weightKg;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BaggageStatus status = BaggageStatus.CHECKED_IN;

    @Enumerated(EnumType.STRING)
    @Column(name = "cargo_compartment", nullable = false, length = 30)
    private CargoCompartment cargoCompartment = CargoCompartment.AFT_HOLD;

    @Column(name = "rfid_epc", unique = true, length = 64)
    private String rfidEpc;

    @Column(name = "destination_carousel", length = 20)
    private String destinationCarousel = "CAROUSEL-3";

    @Column(name = "last_scanned_at")
    private Instant lastScannedAt = Instant.now();

    @Column(name = "last_scanned_location", length = 100)
    private String lastScannedLocation = "Check-in Counter Desk";

    public BaggageItem() {
    }

    public BaggageItem(String tagNumber, Passenger passenger, Flight flight, CheckInRecord checkInRecord,
                       BigDecimal weightKg, CargoCompartment cargoCompartment, String rfidEpc,
                       String destinationCarousel) {
        this.tagNumber = tagNumber;
        this.passenger = passenger;
        this.flight = flight;
        this.checkInRecord = checkInRecord;
        this.weightKg = weightKg;
        this.cargoCompartment = cargoCompartment != null ? cargoCompartment : CargoCompartment.AFT_HOLD;
        this.rfidEpc = rfidEpc;
        this.destinationCarousel = destinationCarousel != null ? destinationCarousel : "CAROUSEL-3";
        this.status = BaggageStatus.CHECKED_IN;
        this.lastScannedAt = Instant.now();
        this.lastScannedLocation = "Check-in Counter Desk";
    }

    public String getTagNumber() {
        return tagNumber;
    }

    public void setTagNumber(String tagNumber) {
        this.tagNumber = tagNumber;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public CheckInRecord getCheckInRecord() {
        return checkInRecord;
    }

    public void setCheckInRecord(CheckInRecord checkInRecord) {
        this.checkInRecord = checkInRecord;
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
