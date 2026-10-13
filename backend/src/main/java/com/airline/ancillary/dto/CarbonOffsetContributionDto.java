package com.airline.ancillary.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class CarbonOffsetContributionDto {

    private Long id;
    private Long bookingId;
    private Long flightId;
    private String flightNumber;
    private BigDecimal co2KgOffset;
    private BigDecimal contributionAmount;
    private BigDecimal safInvestmentShare;
    private String certificateNumber;
    private Instant createdAt;

    public CarbonOffsetContributionDto() {
    }

    public CarbonOffsetContributionDto(Long id, Long bookingId, Long flightId,
                                       String flightNumber, BigDecimal co2KgOffset,
                                       BigDecimal contributionAmount, BigDecimal safInvestmentShare,
                                       String certificateNumber, Instant createdAt) {
        this.id = id;
        this.bookingId = bookingId;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.co2KgOffset = co2KgOffset;
        this.contributionAmount = contributionAmount;
        this.safInvestmentShare = safInvestmentShare;
        this.certificateNumber = certificateNumber;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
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

    public BigDecimal getCo2KgOffset() {
        return co2KgOffset;
    }

    public void setCo2KgOffset(BigDecimal co2KgOffset) {
        this.co2KgOffset = co2KgOffset;
    }

    public BigDecimal getContributionAmount() {
        return contributionAmount;
    }

    public void setContributionAmount(BigDecimal contributionAmount) {
        this.contributionAmount = contributionAmount;
    }

    public BigDecimal getSafInvestmentShare() {
        return safInvestmentShare;
    }

    public void setSafInvestmentShare(BigDecimal safInvestmentShare) {
        this.safInvestmentShare = safInvestmentShare;
    }

    public String getCertificateNumber() {
        return certificateNumber;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
