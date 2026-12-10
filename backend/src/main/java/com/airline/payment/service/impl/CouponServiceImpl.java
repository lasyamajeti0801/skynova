package com.airline.payment.service.impl;

import com.airline.payment.dto.ApplyCouponRequest;
import com.airline.payment.dto.ApplyCouponResponse;
import com.airline.payment.entity.Coupon;
import com.airline.payment.enums.DiscountType;
import com.airline.payment.repository.CouponRepository;
import com.airline.payment.service.CouponService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Optional;

@Service
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;

    public CouponServiceImpl(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ApplyCouponResponse validateAndApplyCoupon(ApplyCouponRequest request) {
        String code = request.getCode().trim().toUpperCase();
        Optional<Coupon> couponOpt = couponRepository.findByCodeIgnoreCaseAndActiveTrue(code);

        if (couponOpt.isEmpty()) {
            return new ApplyCouponResponse(false, code, BigDecimal.ZERO, request.getBookingAmount(),
                    "Invalid or inactive promotional coupon code");
        }

        Coupon coupon = couponOpt.get();
        Instant now = Instant.now();

        if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {
            return new ApplyCouponResponse(false, code, BigDecimal.ZERO, request.getBookingAmount(),
                    "Coupon " + code + " has expired or is not yet active");
        }

        if (coupon.getUsedCount() >= coupon.getUsageLimit()) {
            return new ApplyCouponResponse(false, code, BigDecimal.ZERO, request.getBookingAmount(),
                    "Coupon " + code + " has reached its maximum global redemption limit");
        }

        if (request.getBookingAmount().compareTo(coupon.getMinBookingAmount()) < 0) {
            return new ApplyCouponResponse(false, code, BigDecimal.ZERO, request.getBookingAmount(),
                    "Minimum booking amount of $" + coupon.getMinBookingAmount() + " is required to apply " + code);
        }

        // Calculate discount
        BigDecimal discount;
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = request.getBookingAmount().multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100.00"), 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscountCap() != null && discount.compareTo(coupon.getMaxDiscountCap()) > 0) {
                discount = coupon.getMaxDiscountCap();
            }
        } else {
            discount = coupon.getDiscountValue();
        }

        BigDecimal revisedTotal = request.getBookingAmount().subtract(discount).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        return new ApplyCouponResponse(
                true,
                code,
                discount,
                revisedTotal,
                "Coupon " + code + " applied successfully! You saved $" + discount
        );
    }

    @Override
    @Transactional
    public void recordCouponUsage(String code) {
        couponRepository.findByCodeIgnoreCaseAndActiveTrue(code.trim().toUpperCase()).ifPresent(coupon -> {
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponRepository.save(coupon);
        });
    }
}
