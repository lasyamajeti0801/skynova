package com.airline.maintenance.enums;

public enum MelCategory {
    NONE("No deferral permitted / Must rectify before flight"),
    CAT_A_URGENT("Category A - Specified flight/interval limit"),
    CAT_B_3_DAYS("Category B - 3 consecutive calendar days (72 hours)"),
    CAT_C_10_DAYS("Category C - 10 consecutive calendar days"),
    CAT_D_120_DAYS("Category D - 120 consecutive calendar days");

    private final String description;

    MelCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
