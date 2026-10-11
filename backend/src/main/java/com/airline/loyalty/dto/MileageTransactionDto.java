package com.airline.loyalty.dto;

import com.airline.loyalty.enums.TransactionType;

import java.time.Instant;

public class MileageTransactionDto {

    private Long id;
    private Long loyaltyAccountId;
    private String accountNumber;
    private Long bookingId;
    private Long flightId;
    private TransactionType transactionType;
    private long points;
    private String description;
    private Instant transactionDate;

    public MileageTransactionDto() {
    }

    public MileageTransactionDto(Long id, Long loyaltyAccountId, String accountNumber,
                                 Long bookingId, Long flightId, TransactionType transactionType,
                                 long points, String description, Instant transactionDate) {
        this.id = id;
        this.loyaltyAccountId = loyaltyAccountId;
        this.accountNumber = accountNumber;
        this.bookingId = bookingId;
        this.flightId = flightId;
        this.transactionType = transactionType;
        this.points = points;
        this.description = description;
        this.transactionDate = transactionDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getLoyaltyAccountId() {
        return loyaltyAccountId;
    }

    public void setLoyaltyAccountId(Long loyaltyAccountId) {
        this.loyaltyAccountId = loyaltyAccountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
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

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public long getPoints() {
        return points;
    }

    public void setPoints(long points) {
        this.points = points;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Instant transactionDate) {
        this.transactionDate = transactionDate;
    }
}
