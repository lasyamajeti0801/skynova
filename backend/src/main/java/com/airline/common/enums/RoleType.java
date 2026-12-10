package com.airline.common.enums;

/**
 * Enumeration of all 10 authorized system roles within the airline and airport enterprise domains.
 */
public enum RoleType {
    ROLE_SUPER_ADMIN("Super Administrator"),
    ROLE_AIRPORT_ADMIN("Airport Administrator"),
    ROLE_AIRLINE_ADMIN("Airline Administrator"),
    ROLE_FLIGHT_OPS_MANAGER("Flight Operations Manager"),
    ROLE_GROUND_STAFF("Ground Turnaround Staff"),
    ROLE_CHECKIN_STAFF("Check-in Counter Staff"),
    ROLE_SECURITY_STAFF("Security & Gate Screening Staff"),
    ROLE_FINANCE_STAFF("Finance & Revenue Staff"),
    ROLE_CUSTOMER("Registered Customer / Traveler"),
    ROLE_CUSTOMER_SUPPORT("Customer Support Representative");

    private final String displayName;

    RoleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
