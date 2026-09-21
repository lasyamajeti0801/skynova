package com.airline.payment.service;

import com.airline.payment.dto.ApplyCouponRequest;
import com.airline.payment.dto.ApplyCouponResponse;

public interface CouponService {

    ApplyCouponResponse validateAndApplyCoupon(ApplyCouponRequest request);

    void recordCouponUsage(String code);
}
