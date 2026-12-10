package com.airline.ancillary.enums;

public enum AncillaryCategory {
    DINING_PREORDER("Pre-ordered In-Flight Meals & Beverages"),
    SATELLITE_WIFI("High-Speed Satellite In-Flight Connectivity"),
    SEAT_ADDON("Extra Legroom & Preferred Cabin Seating"),
    AIRPORT_VIP("Fast-Track Security & Lounge Escort"),
    CARBON_OFFSET("Sustainable Aviation Fuel (SAF) Carbon Offset");

    private final String description;

    AncillaryCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
