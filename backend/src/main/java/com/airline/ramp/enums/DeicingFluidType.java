package com.airline.ramp.enums;

public enum DeicingFluidType {
    TYPE_I_DEICE("Type I Orange De-icing Fluid (Heated Water/Glycol)"),
    TYPE_IV_ANTI_ICE("Type IV Green Anti-icing Fluid (Advanced Holdover)");

    private final String description;

    DeicingFluidType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
