package com.airline.baggage.dto;

import com.airline.baggage.enums.CargoCompartment;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class RegisterBaggageRequest {

    @NotNull(message = "Passenger ID is required")
    private Long passengerId;

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    private Long checkInRecordId;

    @NotNull(message = "Baggage weight is required")
    @DecimalMin(value = "0.50", message = "Minimum baggage weight is 0.5 kg")
    private BigDecimal weightKg;

    private CargoCompartment cargoCompartment = CargoCompartment.AFT_HOLD;
    private String destinationCarousel;

    public RegisterBaggageRequest() {
    }

    public RegisterBaggageRequest(Long passengerId, Long flightId, Long checkInRecordId,
                                  BigDecimal weightKg, CargoCompartment cargoCompartment,
                                  String destinationCarousel) {
        this.passengerId = passengerId;
        this.flightId = flightId;
        this.checkInRecordId = checkInRecordId;
        this.weightKg = weightKg;
        this.cargoCompartment = cargoCompartment != null ? cargoCompartment : CargoCompartment.AFT_HOLD;
        this.destinationCarousel = destinationCarousel;
    }

    public Long getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(Long passengerId) {
        this.passengerId = passengerId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public Long getCheckInRecordId() {
        return checkInRecordId;
    }

    public void setCheckInRecordId(Long checkInRecordId) {
        this.checkInRecordId = checkInRecordId;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public CargoCompartment getCargoCompartment() {
        return cargoCompartment;
    }

    public void setCargoCompartment(CargoCompartment cargoCompartment) {
        this.cargoCompartment = cargoCompartment;
    }

    public String getDestinationCarousel() {
        return destinationCarousel;
    }

    public void setDestinationCarousel(String destinationCarousel) {
        this.destinationCarousel = destinationCarousel;
    }
}
