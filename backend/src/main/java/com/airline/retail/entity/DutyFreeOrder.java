package com.airline.retail.entity;

import com.airline.booking.entity.Booking;
import com.airline.common.entity.BaseEntity;
import com.airline.retail.enums.DutyFreeOrderStatus;
import com.airline.retail.enums.PickupType;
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
@Table(name = "duty_free_orders")
public class DutyFreeOrder extends BaseEntity {

    @Column(name = "order_reference", nullable = false, unique = true, length = 30)
    private String orderReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private DutyFreeProduct product;

    @Column(name = "quantity", nullable = false)
    private int quantity = 1;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "pickup_type", nullable = false, length = 20)
    private PickupType pickupType = PickupType.GATE_DELIVERY;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    private DutyFreeOrderStatus orderStatus = DutyFreeOrderStatus.ORDERED;

    public DutyFreeOrder() {
    }

    public DutyFreeOrder(String orderReference, Booking booking, DutyFreeProduct product,
                         int quantity, BigDecimal unitPrice, BigDecimal totalPrice,
                         PickupType pickupType) {
        this.orderReference = orderReference;
        this.booking = booking;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.pickupType = pickupType != null ? pickupType : PickupType.GATE_DELIVERY;
        this.orderStatus = DutyFreeOrderStatus.ORDERED;
    }

    public String getOrderReference() {
        return orderReference;
    }

    public void setOrderReference(String orderReference) {
        this.orderReference = orderReference;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public DutyFreeProduct getProduct() {
        return product;
    }

    public void setProduct(DutyFreeProduct product) {
        this.product = product;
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
}
