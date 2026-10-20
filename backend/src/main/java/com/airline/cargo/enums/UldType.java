package com.airline.cargo.enums;

public enum UldType {
    AKE_LD3("AKE Half-Width Lower Deck Container"),
    AKH_LD3_45("AKH Contoured Lower Deck Container"),
    PMC_PALLET("PMC Standard Main/Lower Deck Pallet"),
    PAG_PALLET("PAG Standard Universal Aircraft Pallet");

    private final String description;

    UldType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
