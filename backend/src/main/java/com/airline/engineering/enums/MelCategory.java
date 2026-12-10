package com.airline.engineering.enums;

public enum MelCategory {
    CAT_A("Category A - Specified in remarks/intervals"),
    CAT_B("Category B - Rectification within 3 consecutive calendar days"),
    CAT_C("Category C - Rectification within 10 consecutive calendar days"),
    CAT_D("Category D - Rectification within 120 consecutive calendar days");

    private final String description;

    MelCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
