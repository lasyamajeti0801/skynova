package com.airline.aircraft.enums;

/**
 * Operational lifecycle status for individual airframes in the carrier fleet.
 */
public enum AircraftStatus {
    AVAILABLE,
    ASSIGNED,
    IN_FLIGHT,
    MAINTENANCE,
    GROUNDED,
    RETIRED;

    public boolean isFlightEligible() {
        return this == AVAILABLE || this == ASSIGNED;
    }
}
