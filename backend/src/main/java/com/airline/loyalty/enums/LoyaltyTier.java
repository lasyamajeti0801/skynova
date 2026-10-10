package com.airline.loyalty.enums;

public enum LoyaltyTier {
    BRONZE("SkyHigh Bronze", 0, 0, 1.00),
    SILVER("SkyHigh Silver", 25000, 20, 1.25),
    GOLD("SkyHigh Gold", 50000, 40, 1.50),
    PLATINUM("SkyHigh Platinum", 100000, 70, 1.75),
    DIAMOND("SkyHigh Diamond", 175000, 100, 2.00);

    private final String displayName;
    private final long qualifyingPoints;
    private final int qualifyingSectors;
    private final double bonusMultiplier;

    LoyaltyTier(String displayName, long qualifyingPoints, int qualifyingSectors, double bonusMultiplier) {
        this.displayName = displayName;
        this.qualifyingPoints = qualifyingPoints;
        this.qualifyingSectors = qualifyingSectors;
        this.bonusMultiplier = bonusMultiplier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public long getQualifyingPoints() {
        return qualifyingPoints;
    }

    public int getQualifyingSectors() {
        return qualifyingSectors;
    }

    public double getBonusMultiplier() {
        return bonusMultiplier;
    }
}
