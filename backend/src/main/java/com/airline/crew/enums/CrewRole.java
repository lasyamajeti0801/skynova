package com.airline.crew.enums;

public enum CrewRole {
    CAPTAIN("Pilot in Command (PIC)"),
    FIRST_OFFICER("Second in Command (SIC)"),
    FLIGHT_PURSER("In-flight Service Lead / Purser"),
    FLIGHT_ATTENDANT("Cabin Crew Member"),
    MAINTENANCE_ENGINEER("Licensed Aircraft Maintenance Engineer");

    private final String description;

    CrewRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
