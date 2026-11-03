package com.airline.engineering.enums;

public enum PartServiceabilityStatus {
    SERVICEABLE("Serviceable - Ready for Flight Installation"),
    UNSERVICEABLE("Unserviceable - Quarantine for Bench Test"),
    IN_OVERHAUL("In Overhaul - Shop Repair Station");

    private final String description;

    PartServiceabilityStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
