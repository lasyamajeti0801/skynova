package com.airline.sustainability.enums;

public enum OffsetProjectType {
    REFORESTATION("Native Bio-Diversity Afforestation"),
    DIRECT_AIR_CAPTURE("Direct Air Carbon Mineralization"),
    OCEAN_KELP_RESTORATION("Blue Carbon Coastal Kelp Restoration"),
    METHANE_CAPTURE("Agricultural & Landfill Methane Abatement");

    private final String description;

    OffsetProjectType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
