package com.airline.brs.enums;

public enum BrsCheckpointType {
    CHECK_IN("Check-in Counter Tagging"),
    EDS_SCREENING("Explosive Detection Level 1/2 Tomography"),
    MAKEUP_AREA("Automated Baggage Sorting Makeup Carousel"),
    CONTAINER_LOADED("Unit Load Device ULD Pallet Loading"),
    RAMP_TUG("Apron Tug Cart Dispatch to Stand"),
    AIRCRAFT_BULK_LOADED("Aircraft Lower Cargo Hold Stowed"),
    ARRIVALS_CAROUSEL("Inbound Destination Baggage Carousel Reclaim");

    private final String description;

    BrsCheckpointType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
