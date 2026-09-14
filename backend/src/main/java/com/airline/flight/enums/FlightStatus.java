package com.airline.flight.enums;

/**
 * State machine representing the real-time operational lifecycle of a commercial flight.
 */
public enum FlightStatus {
    SCHEDULED,
    BOARDING,
    DEPARTED,
    IN_AIR,
    LANDED,
    DELAYED,
    CANCELLED,
    COMPLETED;

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED;
    }

    public boolean canTransitionTo(FlightStatus target) {
        if (this == target) {
            return true;
        }
        if (this.isTerminal()) {
            return false;
        }
        // CANCELLED can happen from SCHEDULED, BOARDING, or DELAYED
        if (target == CANCELLED) {
            return this == SCHEDULED || this == BOARDING || this == DELAYED;
        }
        // DELAYED can occur before departure
        if (target == DELAYED) {
            return this == SCHEDULED || this == BOARDING;
        }

        return switch (this) {
            case SCHEDULED -> target == BOARDING || target == DELAYED;
            case DELAYED -> target == BOARDING || target == SCHEDULED;
            case BOARDING -> target == DEPARTED;
            case DEPARTED -> target == IN_AIR;
            case IN_AIR -> target == LANDED;
            case LANDED -> target == COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
