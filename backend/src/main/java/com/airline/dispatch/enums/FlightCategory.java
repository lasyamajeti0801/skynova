package com.airline.dispatch.enums;

public enum FlightCategory {
    VFR("Visual Flight Rules (Ceiling > 3000ft, Vis > 5SM)"),
    MVFR("Marginal VFR (Ceiling 1000-3000ft, Vis 3-5SM)"),
    IFR("Instrument Flight Rules (Ceiling 500-1000ft, Vis 1-3SM)"),
    LIFR("Low IFR (Ceiling < 500ft, Vis < 1SM)");

    private final String description;

    FlightCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
