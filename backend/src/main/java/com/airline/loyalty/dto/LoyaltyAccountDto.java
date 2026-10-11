package com.airline.loyalty.dto;

import com.airline.loyalty.enums.LoyaltyTier;

import java.math.BigDecimal;
import java.time.Instant;

public class LoyaltyAccountDto {

    private Long id;
    private Long userId;
    private String accountNumber;
    private LoyaltyTier tier;
    private String tierDisplayName;
    private long pointsBalance;
    private long lifetimePoints;
    private long tierQualifyingPoints;
    private int tierQualifyingSectors;
    private BigDecimal tierBonusMultiplier;
    private boolean loungeAccess;
    private boolean priorityCheckin;
    private boolean priorityBoarding;
    private int extraBaggageKg;
    private boolean freeSeatSelection;
    private Instant tierStartDate;
    private Instant tierExpiryDate;

    public LoyaltyAccountDto() {
    }

    public LoyaltyAccountDto(Long id, Long userId, String accountNumber, LoyaltyTier tier,
                             String tierDisplayName, long pointsBalance, long lifetimePoints,
                             long tierQualifyingPoints, int tierQualifyingSectors,
                             BigDecimal tierBonusMultiplier, boolean loungeAccess,
                             boolean priorityCheckin, boolean priorityBoarding,
                             int extraBaggageKg, boolean freeSeatSelection,
                             Instant tierStartDate, Instant tierExpiryDate) {
        this.id = id;
        this.userId = userId;
        this.accountNumber = accountNumber;
        this.tier = tier;
        this.tierDisplayName = tierDisplayName;
        this.pointsBalance = pointsBalance;
        this.lifetimePoints = lifetimePoints;
        this.tierQualifyingPoints = tierQualifyingPoints;
        this.tierQualifyingSectors = tierQualifyingSectors;
        this.tierBonusMultiplier = tierBonusMultiplier;
        this.loungeAccess = loungeAccess;
        this.priorityCheckin = priorityCheckin;
        this.priorityBoarding = priorityBoarding;
        this.extraBaggageKg = extraBaggageKg;
        this.freeSeatSelection = freeSeatSelection;
        this.tierStartDate = tierStartDate;
        this.tierExpiryDate = tierExpiryDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public LoyaltyTier getTier() {
        return tier;
    }

    public void setTier(LoyaltyTier tier) {
        this.tier = tier;
    }

    public String getTierDisplayName() {
        return tierDisplayName;
    }

    public void setTierDisplayName(String tierDisplayName) {
        this.tierDisplayName = tierDisplayName;
    }

    public long getPointsBalance() {
        return pointsBalance;
    }

    public void setPointsBalance(long pointsBalance) {
        this.pointsBalance = pointsBalance;
    }

    public long getLifetimePoints() {
        return lifetimePoints;
    }

    public void setLifetimePoints(long lifetimePoints) {
        this.lifetimePoints = lifetimePoints;
    }

    public long getTierQualifyingPoints() {
        return tierQualifyingPoints;
    }

    public void setTierQualifyingPoints(long tierQualifyingPoints) {
        this.tierQualifyingPoints = tierQualifyingPoints;
    }

    public int getTierQualifyingSectors() {
        return tierQualifyingSectors;
    }

    public void setTierQualifyingSectors(int tierQualifyingSectors) {
        this.tierQualifyingSectors = tierQualifyingSectors;
    }

    public BigDecimal getTierBonusMultiplier() {
        return tierBonusMultiplier;
    }

    public void setTierBonusMultiplier(BigDecimal tierBonusMultiplier) {
        this.tierBonusMultiplier = tierBonusMultiplier;
    }

    public boolean isLoungeAccess() {
        return loungeAccess;
    }

    public void setLoungeAccess(boolean loungeAccess) {
        this.loungeAccess = loungeAccess;
    }

    public boolean isPriorityCheckin() {
        return priorityCheckin;
    }

    public void setPriorityCheckin(boolean priorityCheckin) {
        this.priorityCheckin = priorityCheckin;
    }

    public boolean isPriorityBoarding() {
        return priorityBoarding;
    }

    public void setPriorityBoarding(boolean priorityBoarding) {
        this.priorityBoarding = priorityBoarding;
    }

    public int getExtraBaggageKg() {
        return extraBaggageKg;
    }

    public void setExtraBaggageKg(int extraBaggageKg) {
        this.extraBaggageKg = extraBaggageKg;
    }

    public boolean isFreeSeatSelection() {
        return freeSeatSelection;
    }

    public void setFreeSeatSelection(boolean freeSeatSelection) {
        this.freeSeatSelection = freeSeatSelection;
    }

    public Instant getTierStartDate() {
        return tierStartDate;
    }

    public void setTierStartDate(Instant tierStartDate) {
        this.tierStartDate = tierStartDate;
    }

    public Instant getTierExpiryDate() {
        return tierExpiryDate;
    }

    public void setTierExpiryDate(Instant tierExpiryDate) {
        this.tierExpiryDate = tierExpiryDate;
    }
}
