package com.airline.ancillary.entity;

import com.airline.ancillary.enums.AncillaryCategory;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "ancillary_catalog")
public class AncillaryItem extends BaseEntity {

    @Column(name = "service_code", nullable = false, unique = true, length = 30)
    private String serviceCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private AncillaryCategory category;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "available_cabin_classes", length = 100)
    private String availableCabinClasses;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public AncillaryItem() {
    }

    public AncillaryItem(String serviceCode, AncillaryCategory category, String title,
                         String description, BigDecimal price, String currency,
                         String availableCabinClasses, boolean isActive) {
        this.serviceCode = serviceCode;
        this.category = category;
        this.title = title;
        this.description = description;
        this.price = price;
        this.currency = currency != null ? currency : "USD";
        this.availableCabinClasses = availableCabinClasses;
        this.isActive = isActive;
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
