package com.airline.loyalty.enums;

public enum TransactionType {
    FLIGHT_EARN("Mileage earned from commercial sector flight"),
    TIER_BONUS("Elite tier accrual bonus points"),
    AWARD_REDEMPTION("Points redeemed for award flight or upgrade"),
    PURCHASED_POINTS("Purchased bonus loyalty points"),
    EXPIRATION("Points expired due to account inactivity"),
    TRANSFER_IN("Points received from family member pool"),
    TRANSFER_OUT("Points contributed to family member pool");

    private final String description;

    TransactionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
