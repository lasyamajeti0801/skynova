package com.airline.retail.enums;

public enum ProductCategory {
    PERFUMES_COSMETICS("Perfumes, Skincare & Luxury Cosmetics"),
    LIQUOR_TOBACCO("Aged Single Malts, Fine Wines & Spirits"),
    WATCHES_JEWELRY("Swiss Timepieces & Haute Horlogerie"),
    CONFECTIONERY("Artisanal Chocolates & Confections"),
    TECH_TRAVEL("Noise-Canceling Tech & Travel Accessories");

    private final String description;

    ProductCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
