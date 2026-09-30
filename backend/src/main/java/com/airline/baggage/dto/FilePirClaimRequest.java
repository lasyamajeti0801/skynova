package com.airline.baggage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class FilePirClaimRequest {

    @NotBlank(message = "PNR reference is required")
    private String pnr;

    @NotNull(message = "Passenger ID is required")
    private Long passengerId;

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    private String tagNumber;

    @NotBlank(message = "Bag description and brand/color is required")
    private String bagDescription;

    private String deliveryAddress;
    private String contactPhone;

    public FilePirClaimRequest() {
    }

    public FilePirClaimRequest(String pnr, Long passengerId, Long flightId, String tagNumber,
                               String bagDescription, String deliveryAddress, String contactPhone) {
        this.pnr = pnr;
        this.passengerId = passengerId;
        this.flightId = flightId;
        this.tagNumber = tagNumber;
        this.bagDescription = bagDescription;
        this.deliveryAddress = deliveryAddress;
        this.contactPhone = contactPhone;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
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

    public String getTagNumber() {
        return tagNumber;
    }

    public void setTagNumber(String tagNumber) {
        this.tagNumber = tagNumber;
    }

    public String getBagDescription() {
        return bagDescription;
    }

    public void setBagDescription(String bagDescription) {
        this.bagDescription = bagDescription;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
}
