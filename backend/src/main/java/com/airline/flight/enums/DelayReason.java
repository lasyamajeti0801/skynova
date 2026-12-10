package com.airline.flight.enums;

/**
 * Standard IATA delay categorization codes for dispatch forensic records.
 */
public enum DelayReason {
    WEATHER("Severe Weather / Meteorological Disruption"),
    TECHNICAL("Aircraft Technical & Mechanical Maintenance"),
    AIR_TRAFFIC_CONTROL("Air Traffic Control (ATC) Flow Restriction"),
    SECURITY("Airport Security Screening / Evacuation"),
    CREW("Flight Crew Rest Limit / Late Arrival"),
    LATE_INBOUND_AIRCRAFT("Late Inbound Aircraft Turnaround"),
    GROUND_HANDLING("Ramp Handling / Fueling / Baggage Loading"),
    OTHER("Unforeseen Operational Delay");

    private final String description;

    DelayReason(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
