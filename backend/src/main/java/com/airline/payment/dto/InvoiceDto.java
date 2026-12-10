package com.airline.payment.dto;

import com.airline.payment.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class InvoiceDto {

    private Long id;
    private String invoiceNumber;
    private Long bookingId;
    private String pnr;
    private String customerName;
    private String customerEmail;
    private String billingAddress;
    private String taxId;
    private BigDecimal baseAmount;
    private BigDecimal fuelSurcharge;
    private BigDecimal airportTax;
    private BigDecimal vatAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private InvoiceStatus invoiceStatus;
    private Instant issuedAt;

    public InvoiceDto() {
    }

    public InvoiceDto(Long id, String invoiceNumber, Long bookingId, String pnr,
                      String customerName, String customerEmail, String billingAddress,
                      String taxId, BigDecimal baseAmount, BigDecimal fuelSurcharge,
                      BigDecimal airportTax, BigDecimal vatAmount, BigDecimal discountAmount,
                      BigDecimal totalAmount, InvoiceStatus invoiceStatus, Instant issuedAt) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.bookingId = bookingId;
        this.pnr = pnr;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.billingAddress = billingAddress;
        this.taxId = taxId;
        this.baseAmount = baseAmount;
        this.fuelSurcharge = fuelSurcharge;
        this.airportTax = airportTax;
        this.vatAmount = vatAmount;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
        this.invoiceStatus = invoiceStatus;
        this.issuedAt = issuedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public void setBaseAmount(BigDecimal baseAmount) {
        this.baseAmount = baseAmount;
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

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public InvoiceStatus getInvoiceStatus() {
        return invoiceStatus;
    }

    public void setInvoiceStatus(InvoiceStatus invoiceStatus) {
        this.invoiceStatus = invoiceStatus;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }
}
