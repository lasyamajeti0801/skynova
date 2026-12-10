package com.airline.payment.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.payment.dto.ApplyCouponRequest;
import com.airline.payment.dto.ApplyCouponResponse;
import com.airline.payment.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coupons")
@Tag(name = "Promotions & Coupons", description = "Endpoints for applying and validating promotional discount coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate and preview promotional coupon discount against a booking amount")
    public ResponseEntity<ApiResponse<ApplyCouponResponse>> validateCoupon(
            @Valid @RequestBody ApplyCouponRequest request) {
        ApplyCouponResponse response = couponService.validateAndApplyCoupon(request);
        return ResponseEntity.ok(ApiResponse.ok(response.getMessage(), response));
    }
}
