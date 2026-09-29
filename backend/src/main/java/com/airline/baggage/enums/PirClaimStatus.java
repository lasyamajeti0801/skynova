package com.airline.baggage.enums;

public enum PirClaimStatus {
    FILED("Report filed by passenger"),
    LOCATED("Baggage identified at airport node"),
    DISPATCHED("Dispatched via expedited courier to delivery address"),
    RESOLVED("Returned to passenger in good order"),
    COMPENSATED("Settlement paid under Montreal Convention regulations");

    private final String description;

    PirClaimStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
