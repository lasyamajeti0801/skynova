package com.airline.payment.dto;

import java.math.BigDecimal;

public class ApplyCouponResponse {

    private boolean valid;
    private String code;
    private BigDecimal discountAmount;
    private BigDecimal revisedTotalAmount;
    private String message;

    public ApplyCouponResponse() {
    }

    public ApplyCouponResponse(boolean valid, String code, BigDecimal discountAmount,
                               BigDecimal revisedTotalAmount, String message) {
        this.valid = valid;
        this.code = code;
        this.discountAmount = discountAmount;
        this.revisedTotalAmount = revisedTotalAmount;
        this.message = message;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getRevisedTotalAmount() {
        return revisedTotalAmount;
    }

    public void setRevisedTotalAmount(BigDecimal revisedTotalAmount) {
        this.revisedTotalAmount = revisedTotalAmount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
