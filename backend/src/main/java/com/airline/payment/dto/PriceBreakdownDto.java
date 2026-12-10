package com.airline.payment.dto;

import java.math.BigDecimal;

public class PriceBreakdownDto {

    private BigDecimal baseFare;
    private BigDecimal seatSurcharges;
    private BigDecimal fuelSurcharge;
    private BigDecimal airportTax;
    private BigDecimal vatAmount;
    private BigDecimal discountAmount;
    private BigDecimal grandTotal;
    private String currency;

    public PriceBreakdownDto() {
    }

    public PriceBreakdownDto(BigDecimal baseFare, BigDecimal seatSurcharges, BigDecimal fuelSurcharge,
                             BigDecimal airportTax, BigDecimal vatAmount, BigDecimal discountAmount,
                             BigDecimal grandTotal, String currency) {
        this.baseFare = baseFare;
        this.seatSurcharges = seatSurcharges;
        this.fuelSurcharge = fuelSurcharge;
        this.airportTax = airportTax;
        this.vatAmount = vatAmount;
        this.discountAmount = discountAmount;
        this.grandTotal = grandTotal;
        this.currency = currency != null ? currency : "USD";
    }

    public BigDecimal getBaseFare() {
        return baseFare;
    }

    public void setBaseFare(BigDecimal baseFare) {
        this.baseFare = baseFare;
    }

    public BigDecimal getSeatSurcharges() {
        return seatSurcharges;
    }

    public void setSeatSurcharges(BigDecimal seatSurcharges) {
        this.seatSurcharges = seatSurcharges;
    }

    public BigDecimal getFuelSurcharge() {
        return fuelSurcharge;
    }

    public void setFuelSurcharge(BigDecimal fuelSurcharge) {
        this.fuelSurcharge = fuelSurcharge;
    }

    public BigDecimal getAirportTax() {
        return airportTax;
    }

    public void setAirportTax(BigDecimal airportTax) {
        this.airportTax = airportTax;
    }

    public BigDecimal getVatAmount() {
        return vatAmount;
    }

    public void setVatAmount(BigDecimal vatAmount) {
        this.vatAmount = vatAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
