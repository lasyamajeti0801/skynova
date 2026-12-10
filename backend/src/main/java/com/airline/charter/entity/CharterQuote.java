package com.airline.charter.entity;

import com.airline.airport.entity.Airport;
import com.airline.charter.enums.CharterQuoteStatus;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "charter_quotes")
public class CharterQuote extends BaseEntity {

    @Column(name = "quote_number", nullable = false, unique = true, length = 25)
    private String quoteNumber;

    @Column(name = "client_name", nullable = false, length = 150)
    private String clientName;

    @Column(name = "client_email", nullable = false, length = 150)
    private String clientEmail;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "charter_aircraft_id", nullable = false)
    private CharterAircraft charterAircraft;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "departure_airport_id", nullable = false)
    private Airport departureAirport;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "arrival_airport_id", nullable = false)
    private Airport arrivalAirport;

    @Column(name = "flight_date", nullable = false)
    private LocalDate flightDate;

    @Column(name = "flight_hours_estimated", nullable = false, precision = 4, scale = 1)
    private BigDecimal flightHoursEstimated;

    @Column(name = "base_charter_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseCharterCost;

    @Column(name = "fbo_handling_fees", nullable = false, precision = 10, scale = 2)
    private BigDecimal fboHandlingFees;

    @Column(name = "gourmet_catering_fees", nullable = false, precision = 10, scale = 2)
    private BigDecimal gourmetCateringFees;

    @Column(name = "total_charter_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCharterPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "quote_status", nullable = false, length = 20)
    private CharterQuoteStatus quoteStatus = CharterQuoteStatus.PROPOSED;

    public CharterQuote() {
    }

    public CharterQuote(String quoteNumber, String clientName, String clientEmail,
                        CharterAircraft charterAircraft, Airport departureAirport,
                        Airport arrivalAirport, LocalDate flightDate,
                        BigDecimal flightHoursEstimated, BigDecimal baseCharterCost,
                        BigDecimal fboHandlingFees, BigDecimal gourmetCateringFees,
                        BigDecimal totalCharterPrice, CharterQuoteStatus quoteStatus) {
        this.quoteNumber = quoteNumber;
        this.clientName = clientName;
        this.clientEmail = clientEmail;
        this.charterAircraft = charterAircraft;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.flightDate = flightDate;
        this.flightHoursEstimated = flightHoursEstimated;
        this.baseCharterCost = baseCharterCost;
        this.fboHandlingFees = fboHandlingFees;
        this.gourmetCateringFees = gourmetCateringFees;
        this.totalCharterPrice = totalCharterPrice;
        this.quoteStatus = quoteStatus != null ? quoteStatus : CharterQuoteStatus.PROPOSED;
    }

    public String getQuoteNumber() {
        return quoteNumber;
    }

    public void setQuoteNumber(String quoteNumber) {
        this.quoteNumber = quoteNumber;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public CharterAircraft getCharterAircraft() {
        return charterAircraft;
    }

    public void setCharterAircraft(CharterAircraft charterAircraft) {
        this.charterAircraft = charterAircraft;
    }

    public Airport getDepartureAirport() {
        return departureAirport;
    }

    public void setDepartureAirport(Airport departureAirport) {
        this.departureAirport = departureAirport;
    }

    public Airport getArrivalAirport() {
        return arrivalAirport;
    }

    public void setArrivalAirport(Airport arrivalAirport) {
        this.arrivalAirport = arrivalAirport;
    }

    public LocalDate getFlightDate() {
        return flightDate;
    }

    public void setFlightDate(LocalDate flightDate) {
        this.flightDate = flightDate;
    }

    public BigDecimal getFlightHoursEstimated() {
        return flightHoursEstimated;
    }

    public void setFlightHoursEstimated(BigDecimal flightHoursEstimated) {
        this.flightHoursEstimated = flightHoursEstimated;
    }

    public BigDecimal getBaseCharterCost() {
        return baseCharterCost;
    }

    public void setBaseCharterCost(BigDecimal baseCharterCost) {
        this.baseCharterCost = baseCharterCost;
    }

    public BigDecimal getFboHandlingFees() {
        return fboHandlingFees;
    }

    public void setFboHandlingFees(BigDecimal fboHandlingFees) {
        this.fboHandlingFees = fboHandlingFees;
    }

    public BigDecimal getGourmetCateringFees() {
        return gourmetCateringFees;
    }

    public void setGourmetCateringFees(BigDecimal gourmetCateringFees) {
        this.gourmetCateringFees = gourmetCateringFees;
    }

    public BigDecimal getTotalCharterPrice() {
        return totalCharterPrice;
    }

    public void setTotalCharterPrice(BigDecimal totalCharterPrice) {
        this.totalCharterPrice = totalCharterPrice;
    }

    public CharterQuoteStatus getQuoteStatus() {
        return quoteStatus;
    }

    public void setQuoteStatus(CharterQuoteStatus quoteStatus) {
        this.quoteStatus = quoteStatus;
    }
}
