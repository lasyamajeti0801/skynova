package com.airline.maintenance.enums;

public enum MaintenanceStatus {
    OPEN("Open / Grounded or Pending Inspection"),
    IN_PROGRESS("Active Rectification by Engineers"),
    DEFERRED("Deferred under Minimum Equipment List (MEL)"),
    CLOSED("Rectified & Certified Airworthy");

    private final String description;

    MaintenanceStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
