package com.airline.retail.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.retail.enums.ProductCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "duty_free_products")
public class DutyFreeProduct extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    private ConcessionStore store;

    @Column(name = "sku", nullable = false, unique = true, length = 30)
    private String sku;

    @Column(name = "product_name", nullable = false, length = 150)
    private String productName;

    @Column(name = "brand", nullable = false, length = 100)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private ProductCategory category;

    @Column(name = "retail_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal retailPrice;

    @Column(name = "duty_free_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal dutyFreePrice;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity = 50;

    @Column(name = "allow_gate_delivery")
    private boolean allowGateDelivery = true;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public DutyFreeProduct() {
    }

    public DutyFreeProduct(ConcessionStore store, String sku, String productName,
                           String brand, ProductCategory category, BigDecimal retailPrice,
                           BigDecimal dutyFreePrice, String currency, int stockQuantity,
                           boolean allowGateDelivery, boolean isActive) {
        this.store = store;
        this.sku = sku;
        this.productName = productName;
        this.brand = brand;
        this.category = category;
        this.retailPrice = retailPrice;
        this.dutyFreePrice = dutyFreePrice;
        this.currency = currency != null ? currency : "USD";
        this.stockQuantity = stockQuantity;
        this.allowGateDelivery = allowGateDelivery;
        this.isActive = isActive;
    }

    public ConcessionStore getStore() {
        return store;
    }

    public void setStore(ConcessionStore store) {
        this.store = store;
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
