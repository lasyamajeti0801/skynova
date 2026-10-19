package com.airline.retail.dto;

import com.airline.retail.enums.DutyFreeOrderStatus;
import com.airline.retail.enums.PickupType;

import java.math.BigDecimal;
import java.time.Instant;

public class DutyFreeOrderDto {

    private Long id;
    private String orderReference;
    private Long bookingId;
    private String pnr;
    private Long productId;
    private String productName;
    private String brand;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private PickupType pickupType;
    private DutyFreeOrderStatus orderStatus;
    private Instant createdAt;

    public DutyFreeOrderDto() {
    }

    public DutyFreeOrderDto(Long id, String orderReference, Long bookingId, String pnr,
                            Long productId, String productName, String brand, int quantity,
                            BigDecimal unitPrice, BigDecimal totalPrice,
                            PickupType pickupType, DutyFreeOrderStatus orderStatus,
                            Instant createdAt) {
        this.id = id;
        this.orderReference = orderReference;
        this.bookingId = bookingId;
        this.pnr = pnr;
        this.productId = productId;
        this.productName = productName;
        this.brand = brand;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.pickupType = pickupType;
        this.orderStatus = orderStatus;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderReference() {
        return orderReference;
    }

    public void setOrderReference(String orderReference) {
        this.orderReference = orderReference;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public PickupType getPickupType() {
        return pickupType;
    }

    public void setPickupType(PickupType pickupType) {
        this.pickupType = pickupType;
    }

    public DutyFreeOrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(DutyFreeOrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
