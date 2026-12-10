package com.airline.baggage.enums;

public enum CargoCompartment {
    FORWARD_HOLD("Forward Lower Cargo Hold (Compartments 1 & 2)"),
    AFT_HOLD("Aft Lower Cargo Hold (Compartments 3 & 4)"),
    BULK_HOLD("Bulk Cargo Hold (Compartment 5 - Loose Stowage)");

    private final String description;

    CargoCompartment(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
