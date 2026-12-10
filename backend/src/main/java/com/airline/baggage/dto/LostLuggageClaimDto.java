package com.airline.baggage.dto;

import com.airline.baggage.enums.PirClaimStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class LostLuggageClaimDto {

    private Long id;
    private String pirReference;
    private String tagNumber;
    private String pnr;
    private String passengerName;
    private String flightNumber;
    private PirClaimStatus claimStatus;
    private String bagDescription;
    private String deliveryAddress;
    private String contactPhone;
    private BigDecimal compensationAmount;
    private Instant filedAt;
    private Instant resolvedAt;

    public LostLuggageClaimDto() {
    }

    public LostLuggageClaimDto(Long id, String pirReference, String tagNumber, String pnr,
                               String passengerName, String flightNumber, PirClaimStatus claimStatus,
                               String bagDescription, String deliveryAddress, String contactPhone,
                               BigDecimal compensationAmount, Instant filedAt, Instant resolvedAt) {
        this.id = id;
        this.pirReference = pirReference;
        this.tagNumber = tagNumber;
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.flightNumber = flightNumber;
        this.claimStatus = claimStatus;
        this.bagDescription = bagDescription;
        this.deliveryAddress = deliveryAddress;
        this.contactPhone = contactPhone;
        this.compensationAmount = compensationAmount;
        this.filedAt = filedAt;
        this.resolvedAt = resolvedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPirReference() {
        return pirReference;
    }

    public void setPirReference(String pirReference) {
        this.pirReference = pirReference;
    }

    public String getTagNumber() {
        return tagNumber;
    }

    public void setTagNumber(String tagNumber) {
        this.tagNumber = tagNumber;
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

    public PirClaimStatus getClaimStatus() {
        return claimStatus;
    }

    public void setClaimStatus(PirClaimStatus claimStatus) {
        this.claimStatus = claimStatus;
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

    public BigDecimal getCompensationAmount() {
        return compensationAmount;
    }

    public void setCompensationAmount(BigDecimal compensationAmount) {
        this.compensationAmount = compensationAmount;
    }

    public Instant getFiledAt() {
        return filedAt;
    }

    public void setFiledAt(Instant filedAt) {
        this.filedAt = filedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
