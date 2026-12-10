package com.airline.retail.dto;

import com.airline.retail.enums.ProductCategory;

import java.math.BigDecimal;

public class DutyFreeProductDto {

    private Long id;
    private Long storeId;
    private String storeName;
    private String sku;
    private String productName;
    private String brand;
    private ProductCategory category;
    private String categoryDescription;
    private BigDecimal retailPrice;
    private BigDecimal dutyFreePrice;
    private BigDecimal savingsPercent;
    private String currency;
    private int stockQuantity;
    private boolean allowGateDelivery;
    private boolean isActive;

    public DutyFreeProductDto() {
    }

    public DutyFreeProductDto(Long id, Long storeId, String storeName, String sku,
                              String productName, String brand, ProductCategory category,
                              String categoryDescription, BigDecimal retailPrice,
                              BigDecimal dutyFreePrice, BigDecimal savingsPercent,
                              String currency, int stockQuantity, boolean allowGateDelivery,
                              boolean isActive) {
        this.id = id;
        this.storeId = storeId;
        this.storeName = storeName;
        this.sku = sku;
        this.productName = productName;
        this.brand = brand;
        this.category = category;
        this.categoryDescription = categoryDescription;
        this.retailPrice = retailPrice;
        this.dutyFreePrice = dutyFreePrice;
        this.savingsPercent = savingsPercent;
        this.currency = currency;
        this.stockQuantity = stockQuantity;
        this.allowGateDelivery = allowGateDelivery;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStoreId() {
        return storeId;
    }

    public void setStoreId(Long storeId) {
        this.storeId = storeId;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public void setCategory(ProductCategory category) {
        this.category = category;
    }

    public String getCategoryDescription() {
        return categoryDescription;
    }

    public void setCategoryDescription(String categoryDescription) {
        this.categoryDescription = categoryDescription;
    }

    public BigDecimal getRetailPrice() {
        return retailPrice;
    }

    public void setRetailPrice(BigDecimal retailPrice) {
        this.retailPrice = retailPrice;
    }

    public BigDecimal getDutyFreePrice() {
        return dutyFreePrice;
    }

    public void setDutyFreePrice(BigDecimal dutyFreePrice) {
        this.dutyFreePrice = dutyFreePrice;
    }

    public BigDecimal getSavingsPercent() {
        return savingsPercent;
    }

    public void setSavingsPercent(BigDecimal savingsPercent) {
        this.savingsPercent = savingsPercent;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public boolean isAllowGateDelivery() {
        return allowGateDelivery;
    }

    public void setAllowGateDelivery(boolean allowGateDelivery) {
        this.allowGateDelivery = allowGateDelivery;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
