package com.airline.loyalty.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.loyalty.enums.LoyaltyTier;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "loyalty_tier_benefits")
public class LoyaltyTierBenefit extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "tier", nullable = false, unique = true, length = 20)
    private LoyaltyTier tier;

    @Column(name = "tier_name", nullable = false, length = 50)
    private String tierName;

    @Column(name = "qualifying_points_needed", nullable = false)
    private long qualifyingPointsNeeded;

    @Column(name = "qualifying_sectors_needed", nullable = false)
    private int qualifyingSectorsNeeded;

    @Column(name = "bonus_multiplier", nullable = false, precision = 4, scale = 2)
    private BigDecimal bonusMultiplier = BigDecimal.ONE;

    @Column(name = "lounge_access", nullable = false)
    private boolean loungeAccess = false;

    @Column(name = "priority_checkin", nullable = false)
    private boolean priorityCheckin = false;

    @Column(name = "priority_boarding", nullable = false)
    private boolean priorityBoarding = false;

    @Column(name = "extra_baggage_kg", nullable = false)
    private int extraBaggageKg = 0;

    @Column(name = "free_seat_selection", nullable = false)
    private boolean freeSeatSelection = false;

    public LoyaltyTierBenefit() {
    }

    public LoyaltyTierBenefit(LoyaltyTier tier, String tierName, long qualifyingPointsNeeded,
                              int qualifyingSectorsNeeded, BigDecimal bonusMultiplier,
                              boolean loungeAccess, boolean priorityCheckin,
                              boolean priorityBoarding, int extraBaggageKg, boolean freeSeatSelection) {
        this.tier = tier;
        this.tierName = tierName;
        this.qualifyingPointsNeeded = qualifyingPointsNeeded;
        this.qualifyingSectorsNeeded = qualifyingSectorsNeeded;
        this.bonusMultiplier = bonusMultiplier;
        this.loungeAccess = loungeAccess;
        this.priorityCheckin = priorityCheckin;
        this.priorityBoarding = priorityBoarding;
        this.extraBaggageKg = extraBaggageKg;
        this.freeSeatSelection = freeSeatSelection;
    }

    public LoyaltyTier getTier() {
        return tier;
    }

    public void setTier(LoyaltyTier tier) {
        this.tier = tier;
    }

    public String getTierName() {
        return tierName;
    }

    public void setTierName(String tierName) {
        this.tierName = tierName;
    }

    public long getQualifyingPointsNeeded() {
        return qualifyingPointsNeeded;
    }

    public void setQualifyingPointsNeeded(long qualifyingPointsNeeded) {
        this.qualifyingPointsNeeded = qualifyingPointsNeeded;
    }

    public int getQualifyingSectorsNeeded() {
        return qualifyingSectorsNeeded;
    }

    public void setQualifyingSectorsNeeded(int qualifyingSectorsNeeded) {
        this.qualifyingSectorsNeeded = qualifyingSectorsNeeded;
    }

    public BigDecimal getBonusMultiplier() {
        return bonusMultiplier;
    }

    public void setBonusMultiplier(BigDecimal bonusMultiplier) {
        this.bonusMultiplier = bonusMultiplier;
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
}
