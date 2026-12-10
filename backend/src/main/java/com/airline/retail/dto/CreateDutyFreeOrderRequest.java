package com.airline.retail.dto;

import com.airline.retail.enums.PickupType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CreateDutyFreeOrderRequest {

    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    @NotNull(message = "Product ID is required")
    private Long productId;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity = 1;

    private PickupType pickupType = PickupType.GATE_DELIVERY;

    public CreateDutyFreeOrderRequest() {
    }

    public CreateDutyFreeOrderRequest(Long bookingId, Long productId, int quantity, PickupType pickupType) {
        this.bookingId = bookingId;
        this.productId = productId;
        this.quantity = quantity;
        this.pickupType = pickupType != null ? pickupType : PickupType.GATE_DELIVERY;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public PickupType getPickupType() {
        return pickupType;
    }

    public void setPickupType(PickupType pickupType) {
        this.pickupType = pickupType;
    }
}
