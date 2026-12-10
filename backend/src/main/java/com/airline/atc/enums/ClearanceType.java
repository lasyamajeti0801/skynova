package com.airline.atc.enums;

public enum ClearanceType {
    PUSHBACK_STARTUP("Pushback & Engine Startup Clearance"),
    TAXI_OUTBOUND("Taxi Clearance via Designated Taxiways"),
    HOLD_SHORT("Hold Short of Active Runway Intersection"),
    LINE_UP_WAIT("Line Up & Wait on Departure Runway"),
    TAKEOFF_ROLL("Cleared for Immediate Takeoff"),
    LANDING_ROLLOUT("Cleared to Land & Vacate Runway"),
    TAXI_INBOUND("Inbound Taxi to Assigned Gate Stand");

    private final String description;

    ClearanceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
