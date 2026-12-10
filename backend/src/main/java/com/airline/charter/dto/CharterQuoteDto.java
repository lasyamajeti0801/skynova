package com.airline.charter.dto;

import com.airline.charter.enums.CharterQuoteStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CharterQuoteDto {

    private Long id;
    private String quoteNumber;
    private String clientName;
    private String clientEmail;
    private Long charterAircraftId;
    private String aircraftModel;
    private String tailNumber;
    private Long departureAirportId;
    private String departureIata;
    private Long arrivalAirportId;
    private String arrivalIata;
    private LocalDate flightDate;
    private BigDecimal flightHoursEstimated;
    private BigDecimal baseCharterCost;
    private BigDecimal fboHandlingFees;
    private BigDecimal gourmetCateringFees;
    private BigDecimal totalCharterPrice;
    private CharterQuoteStatus quoteStatus;

    public CharterQuoteDto() {
    }

    public CharterQuoteDto(Long id, String quoteNumber, String clientName, String clientEmail,
                           Long charterAircraftId, String aircraftModel, String tailNumber,
                           Long departureAirportId, String departureIata,
                           Long arrivalAirportId, String arrivalIata,
                           LocalDate flightDate, BigDecimal flightHoursEstimated,
                           BigDecimal baseCharterCost, BigDecimal fboHandlingFees,
                           BigDecimal gourmetCateringFees, BigDecimal totalCharterPrice,
                           CharterQuoteStatus quoteStatus) {
        this.id = id;
        this.quoteNumber = quoteNumber;
        this.clientName = clientName;
        this.clientEmail = clientEmail;
        this.charterAircraftId = charterAircraftId;
        this.aircraftModel = aircraftModel;
        this.tailNumber = tailNumber;
        this.departureAirportId = departureAirportId;
        this.departureIata = departureIata;
        this.arrivalAirportId = arrivalAirportId;
        this.arrivalIata = arrivalIata;
        this.flightDate = flightDate;
        this.flightHoursEstimated = flightHoursEstimated;
        this.baseCharterCost = baseCharterCost;
        this.fboHandlingFees = fboHandlingFees;
        this.gourmetCateringFees = gourmetCateringFees;
        this.totalCharterPrice = totalCharterPrice;
        this.quoteStatus = quoteStatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getCharterAircraftId() {
        return charterAircraftId;
    }

    public void setCharterAircraftId(Long charterAircraftId) {
        this.charterAircraftId = charterAircraftId;
    }

    public String getAircraftModel() {
        return aircraftModel;
    }

    public void setAircraftModel(String aircraftModel) {
        this.aircraftModel = aircraftModel;
    }

    public String getTailNumber() {
        return tailNumber;
    }

    public void setTailNumber(String tailNumber) {
        this.tailNumber = tailNumber;
    }

    public Long getDepartureAirportId() {
        return departureAirportId;
    }

    public void setDepartureAirportId(Long departureAirportId) {
        this.departureAirportId = departureAirportId;
    }

    public String getDepartureIata() {
        return departureIata;
    }

    public void setDepartureIata(String departureIata) {
        this.departureIata = departureIata;
    }

    public Long getArrivalAirportId() {
        return arrivalAirportId;
    }

    public void setArrivalAirportId(Long arrivalAirportId) {
        this.arrivalAirportId = arrivalAirportId;
    }

    public String getArrivalIata() {
        return arrivalIata;
    }

    public void setArrivalIata(String arrivalIata) {
        this.arrivalIata = arrivalIata;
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
