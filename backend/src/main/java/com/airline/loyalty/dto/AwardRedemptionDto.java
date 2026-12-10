package com.airline.loyalty.dto;

import com.airline.loyalty.enums.RedemptionStatus;
import com.airline.loyalty.enums.RewardType;

import java.time.Instant;

public class AwardRedemptionDto {

    private Long id;
    private String redemptionCode;
    private Long loyaltyAccountId;
    private String accountNumber;
    private RewardType rewardType;
    private String rewardDisplayName;
    private long pointsSpent;
    private RedemptionStatus status;
    private Instant expiryDate;
    private Instant usedAt;
    private Instant createdAt;

    public AwardRedemptionDto() {
    }

    public AwardRedemptionDto(Long id, String redemptionCode, Long loyaltyAccountId,
                              String accountNumber, RewardType rewardType, String rewardDisplayName,
                              long pointsSpent, RedemptionStatus status, Instant expiryDate,
                              Instant usedAt, Instant createdAt) {
        this.id = id;
        this.redemptionCode = redemptionCode;
        this.loyaltyAccountId = loyaltyAccountId;
        this.accountNumber = accountNumber;
        this.rewardType = rewardType;
        this.rewardDisplayName = rewardDisplayName;
        this.pointsSpent = pointsSpent;
        this.status = status;
        this.expiryDate = expiryDate;
        this.usedAt = usedAt;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRedemptionCode() {
        return redemptionCode;
    }

    public void setRedemptionCode(String redemptionCode) {
        this.redemptionCode = redemptionCode;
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

    public RewardType getRewardType() {
        return rewardType;
    }

    public void setRewardType(RewardType rewardType) {
        this.rewardType = rewardType;
    }

    public String getRewardDisplayName() {
        return rewardDisplayName;
    }

    public void setRewardDisplayName(String rewardDisplayName) {
        this.rewardDisplayName = rewardDisplayName;
    }

    public long getPointsSpent() {
        return pointsSpent;
    }

    public void setPointsSpent(long pointsSpent) {
        this.pointsSpent = pointsSpent;
    }

    public RedemptionStatus getStatus() {
        return status;
    }

    public void setStatus(RedemptionStatus status) {
        this.status = status;
    }

    public Instant getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Instant expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Instant getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(Instant usedAt) {
        this.usedAt = usedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
