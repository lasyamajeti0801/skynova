package com.airline.navigation.enums;

public enum NavigationProcedureType {
    SID("Standard Instrument Departure"),
    STAR("Standard Terminal Arrival Route"),
    RNAV_TRANSITION("Area Navigation RNAV Transition"),
    MISSED_APPROACH("Standard Missed Approach Procedure");

    private final String description;

    NavigationProcedureType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
