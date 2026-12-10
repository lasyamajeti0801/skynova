package com.airline.baggage.dto;

import com.airline.baggage.enums.BaggageStatus;
import com.airline.baggage.enums.CargoCompartment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ScanBaggageRequest {

    @NotBlank(message = "Baggage tag or RFID EPC is required")
    private String tagOrRfid;

    @NotNull(message = "Baggage tracking status is required")
    private BaggageStatus status;

    @NotBlank(message = "Scan location identifier is required")
    private String scannedLocation;

    private String scannedBy;
    private String comments;
    private CargoCompartment cargoCompartment;

    public ScanBaggageRequest() {
    }

    public ScanBaggageRequest(String tagOrRfid, BaggageStatus status, String scannedLocation,
                              String scannedBy, String comments, CargoCompartment cargoCompartment) {
        this.tagOrRfid = tagOrRfid;
        this.status = status;
        this.scannedLocation = scannedLocation;
        this.scannedBy = scannedBy;
        this.comments = comments;
        this.cargoCompartment = cargoCompartment;
    }

    public String getTagOrRfid() {
        return tagOrRfid;
    }

    public void setTagOrRfid(String tagOrRfid) {
        this.tagOrRfid = tagOrRfid;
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

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public CargoCompartment getCargoCompartment() {
        return cargoCompartment;
    }

    public void setCargoCompartment(CargoCompartment cargoCompartment) {
        this.cargoCompartment = cargoCompartment;
    }
}
