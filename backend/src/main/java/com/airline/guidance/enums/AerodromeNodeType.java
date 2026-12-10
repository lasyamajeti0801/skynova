package com.airline.guidance.enums;

public enum AerodromeNodeType {
    GATE_STAND("Aircraft Parking Stand / Gate"),
    TAXIWAY_INTERSECTION("Taxiway Intersection Node"),
    RUNWAY_HOLDING_POINT("Runway Holding Point (CAT III Stop Bar)"),
    DEICING_PAD("Remote De-icing Facility Pad"),
    RUNWAY_ENTRY("Runway Entry & Lineup Intersection");

    private final String description;

    AerodromeNodeType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
