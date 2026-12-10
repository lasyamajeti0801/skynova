package com.airline.loyalty.dto;

import com.airline.loyalty.enums.LoyaltyTier;

public class TierEvaluationResultDto {

    private String accountNumber;
    private LoyaltyTier previousTier;
    private LoyaltyTier currentTier;
    private boolean upgraded;
    private long pointsToNextTier;
    private int sectorsToNextTier;

    public TierEvaluationResultDto() {
    }

    public TierEvaluationResultDto(String accountNumber, LoyaltyTier previousTier,
                                  LoyaltyTier currentTier, boolean upgraded,
                                  long pointsToNextTier, int sectorsToNextTier) {
        this.accountNumber = accountNumber;
        this.previousTier = previousTier;
        this.currentTier = currentTier;
        this.upgraded = upgraded;
        this.pointsToNextTier = pointsToNextTier;
        this.sectorsToNextTier = sectorsToNextTier;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public LoyaltyTier getPreviousTier() {
        return previousTier;
    }

    public void setPreviousTier(LoyaltyTier previousTier) {
        this.previousTier = previousTier;
    }

    public LoyaltyTier getCurrentTier() {
        return currentTier;
    }

    public void setCurrentTier(LoyaltyTier currentTier) {
        this.currentTier = currentTier;
    }

    public boolean isUpgraded() {
        return upgraded;
    }

    public void setUpgraded(boolean upgraded) {
        this.upgraded = upgraded;
    }

    public long getPointsToNextTier() {
        return pointsToNextTier;
    }

    public void setPointsToNextTier(long pointsToNextTier) {
        this.pointsToNextTier = pointsToNextTier;
    }

    public int getSectorsToNextTier() {
        return sectorsToNextTier;
    }

    public void setSectorsToNextTier(int sectorsToNextTier) {
        this.sectorsToNextTier = sectorsToNextTier;
    }
}
