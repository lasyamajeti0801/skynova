package com.airline.payment.dto;

import com.airline.payment.enums.PaymentMethod;
import com.airline.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class PaymentDto {

    private Long id;
    private Long bookingId;
    private String pnr;
    private String paymentReference;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private BigDecimal amount;
    private String currency;
    private String transactionId;
    private Instant paidAt;
    private String invoiceNumber;

    public PaymentDto() {
    }

    public PaymentDto(Long id, Long bookingId, String pnr, String paymentReference,
                      PaymentMethod paymentMethod, PaymentStatus paymentStatus,
                      BigDecimal amount, String currency, String transactionId,
                      Instant paidAt, String invoiceNumber) {
        this.id = id;
        this.bookingId = bookingId;
        this.pnr = pnr;
        this.paymentReference = paymentReference;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.amount = amount;
        this.currency = currency;
        this.transactionId = transactionId;
        this.paidAt = paidAt;
        this.invoiceNumber = invoiceNumber;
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

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(Instant paidAt) {
        this.paidAt = paidAt;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }
}
