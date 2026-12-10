package com.airline.payment.dto;

import com.airline.payment.enums.RefundStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class RefundDto {

    private Long id;
    private Long bookingId;
    private String pnr;
    private String refundReference;
    private BigDecimal originalAmount;
    private BigDecimal cancellationPenalty;
    private BigDecimal refundAmount;
    private RefundStatus refundStatus;
    private String reason;
    private Instant processedAt;

    public RefundDto() {
    }

    public RefundDto(Long id, Long bookingId, String pnr, String refundReference,
                     BigDecimal originalAmount, BigDecimal cancellationPenalty,
                     BigDecimal refundAmount, RefundStatus refundStatus, String reason,
                     Instant processedAt) {
        this.id = id;
        this.bookingId = bookingId;
        this.pnr = pnr;
        this.refundReference = refundReference;
        this.originalAmount = originalAmount;
        this.cancellationPenalty = cancellationPenalty;
        this.refundAmount = refundAmount;
        this.refundStatus = refundStatus;
        this.reason = reason;
        this.processedAt = processedAt;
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

    public String getRefundReference() {
        return refundReference;
    }

    public void setRefundReference(String refundReference) {
        this.refundReference = refundReference;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
    }

    public BigDecimal getCancellationPenalty() {
        return cancellationPenalty;
    }

    public void setCancellationPenalty(BigDecimal cancellationPenalty) {
        this.cancellationPenalty = cancellationPenalty;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public RefundStatus getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(RefundStatus refundStatus) {
        this.refundStatus = refundStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }
}
