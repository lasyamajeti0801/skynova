package com.airline.cargo.enums;

public enum SpecialHandlingCode {
    GEN("General Cargo - No Special Restrictions"),
    PER("Perishable Cargo - Keep Ventilated"),
    DGR("Dangerous Goods / Hazmat IATA Regulated"),
    VAL("Valuable Cargo - Armored Security Required"),
    PIL("Pharmaceuticals & Healthcare (Cold Chain)"),
    AVI("Live Animals - IATA LAR Compliance"),
    HUM("Human Remains / Compassionate Transport");

    private final String description;

    SpecialHandlingCode(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
