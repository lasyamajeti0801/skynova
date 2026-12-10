package com.airline.retail.enums;

public enum LoungeTierAccess {
    ALL_PREMIUM("All Premium Cabin Passengers & Day Passes"),
    GOLD_ABOVE("Gold Tier, Platinum, Diamond & Business/First"),
    FIRST_CLASS_ONLY("Exclusive First Class & Diamond Elite Members");

    private final String description;

    LoungeTierAccess(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
