package com.airline.baggage.enums;

public enum BaggageStatus {
    CHECKED_IN("Accepted at check-in desk"),
    SECURITY_SCREENED("Cleared security X-ray matrix"),
    SORTED("Sorted to flight baggage cart"),
    LOADED("Loaded into aircraft cargo hold"),
    IN_TRANSIT("Aircraft in flight to destination"),
    UNLOADED("Offloaded at destination airport"),
    CAROUSEL_DELIVERED("Delivered to baggage claim carousel"),
    LOST("Irregularity reported / Under investigation"),
    DAMAGED("Baggage damage reported");

    private final String description;

    BaggageStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
