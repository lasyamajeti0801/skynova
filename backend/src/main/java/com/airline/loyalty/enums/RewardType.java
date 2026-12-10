package com.airline.loyalty.enums;

public enum RewardType {
    AWARD_FLIGHT_DISCOUNT("Award Flight Voucher (10,000 pts = $100 off)", 10000),
    CABIN_UPGRADE_BUSINESS("Cabin Upgrade from Economy to Business Class", 25000),
    CABIN_UPGRADE_FIRST("Cabin Upgrade from Business to First Suite", 45000),
    LOUNGE_ACCESS_PASS("Single-Entry Luxury Airport Lounge Access", 5000),
    EXCESS_BAGGAGE_20KG("Additional 20kg Checked Baggage Allowance", 8000);

    private final String description;
    private final long defaultCostPoints;

    RewardType(String description, long defaultCostPoints) {
        this.description = description;
        this.defaultCostPoints = defaultCostPoints;
    }

    public String getDescription() {
        return description;
    }

    public long getDefaultCostPoints() {
        return defaultCostPoints;
    }
}
