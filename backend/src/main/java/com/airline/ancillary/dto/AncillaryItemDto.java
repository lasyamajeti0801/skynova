package com.airline.ancillary.dto;

import com.airline.ancillary.enums.AncillaryCategory;

import java.math.BigDecimal;

public class AncillaryItemDto {

    private Long id;
    private String serviceCode;
    private AncillaryCategory category;
    private String categoryDisplayName;
    private String title;
    private String description;
    private BigDecimal price;
    private String currency;
    private String availableCabinClasses;
    private boolean isActive;

    public AncillaryItemDto() {
    }

    public AncillaryItemDto(Long id, String serviceCode, AncillaryCategory category,
                            String categoryDisplayName, String title, String description,
                            BigDecimal price, String currency, String availableCabinClasses,
                            boolean isActive) {
        this.id = id;
        this.serviceCode = serviceCode;
        this.category = category;
        this.categoryDisplayName = categoryDisplayName;
        this.title = title;
        this.description = description;
        this.price = price;
        this.currency = currency;
        this.availableCabinClasses = availableCabinClasses;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getServiceCode() {
        return serviceCode;
    }

    public void setServiceCode(String serviceCode) {
        this.serviceCode = serviceCode;
    }

    public AncillaryCategory getCategory() {
        return category;
    }

    public void setCategory(AncillaryCategory category) {
        this.category = category;
    }

    public String getCategoryDisplayName() {
        return categoryDisplayName;
    }

    public void setCategoryDisplayName(String categoryDisplayName) {
        this.categoryDisplayName = categoryDisplayName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getAvailableCabinClasses() {
        return availableCabinClasses;
    }

    public void setAvailableCabinClasses(String availableCabinClasses) {
        this.availableCabinClasses = availableCabinClasses;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
