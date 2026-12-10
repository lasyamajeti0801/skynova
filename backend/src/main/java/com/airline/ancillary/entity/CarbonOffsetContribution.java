package com.airline.ancillary.entity;

import com.airline.booking.entity.Booking;
import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "carbon_offset_contributions")
public class CarbonOffsetContribution extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "co2_kg_offset", nullable = false, precision = 10, scale = 2)
    private BigDecimal co2KgOffset;

    @Column(name = "contribution_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal contributionAmount;

    @Column(name = "saf_investment_share", nullable = false, precision = 4, scale = 2)
    private BigDecimal safInvestmentShare = new BigDecimal("0.80");

    @Column(name = "certificate_number", nullable = false, unique = true, length = 36)
    private String certificateNumber;

    public CarbonOffsetContribution() {
    }

    public CarbonOffsetContribution(Booking booking, Flight flight, BigDecimal co2KgOffset,
                                    BigDecimal contributionAmount, BigDecimal safInvestmentShare,
                                    String certificateNumber) {
        this.booking = booking;
        this.flight = flight;
        this.co2KgOffset = co2KgOffset;
        this.contributionAmount = contributionAmount;
        this.safInvestmentShare = safInvestmentShare != null ? safInvestmentShare : new BigDecimal("0.80");
        this.certificateNumber = certificateNumber;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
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
}
