package com.airline.loyalty.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.loyalty.enums.RedemptionStatus;
import com.airline.loyalty.enums.RewardType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "award_redemptions")
public class AwardRedemption extends BaseEntity {

    @Column(name = "redemption_code", nullable = false, unique = true, length = 36)
    private String redemptionCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loyalty_account_id", nullable = false)
    private LoyaltyAccount loyaltyAccount;

    @Enumerated(EnumType.STRING)
    @Column(name = "reward_type", nullable = false, length = 40)
    private RewardType rewardType;

    @Column(name = "points_spent", nullable = false)
    private long pointsSpent;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RedemptionStatus status = RedemptionStatus.ISSUED;

    @Column(name = "expiry_date", nullable = false)
    private Instant expiryDate;

    @Column(name = "used_at")
    private Instant usedAt;

    public AwardRedemption() {
    }

    public AwardRedemption(String redemptionCode, LoyaltyAccount loyaltyAccount, RewardType rewardType,
                           long pointsSpent, Instant expiryDate) {
        this.redemptionCode = redemptionCode;
        this.loyaltyAccount = loyaltyAccount;
        this.rewardType = rewardType;
        this.pointsSpent = pointsSpent;
        this.status = RedemptionStatus.ISSUED;
        this.expiryDate = expiryDate;
    }

    public String getRedemptionCode() {
        return redemptionCode;
    }

    public void setRedemptionCode(String redemptionCode) {
        this.redemptionCode = redemptionCode;
    }

    public LoyaltyAccount getLoyaltyAccount() {
        return loyaltyAccount;
    }

    public void setLoyaltyAccount(LoyaltyAccount loyaltyAccount) {
        this.loyaltyAccount = loyaltyAccount;
    }

    public RewardType getRewardType() {
        return rewardType;
    }

    public void setRewardType(RewardType rewardType) {
        this.rewardType = rewardType;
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
}
