package com.airline.maintenance.enums;

public enum MaintenanceLogType {
    TRANSIT_CHECK("Routine Pre-Flight / Transit Check"),
    A_CHECK("Scheduled A-Check (500 Flight Hours)"),
    C_CHECK("Heavy Structural C-Check"),
    PILOT_SNAG_REPORT("Pilot Logbook Defect (TLB)"),
    UNSCHEDULED_REPAIR("Unscheduled Line Rectification");

    private final String description;

    MaintenanceLogType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
