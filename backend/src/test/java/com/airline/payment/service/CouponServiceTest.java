package com.airline.payment.service;

import com.airline.payment.dto.ApplyCouponRequest;
import com.airline.payment.dto.ApplyCouponResponse;
import com.airline.payment.entity.Coupon;
import com.airline.payment.enums.DiscountType;
import com.airline.payment.repository.CouponRepository;
import com.airline.payment.service.impl.CouponServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    private CouponService couponService;

    @BeforeEach
    void setUp() {
        couponService = new CouponServiceImpl(couponRepository);
    }

    @Test
    @DisplayName("Should successfully apply valid coupon and calculate discount")
    void testValidateCoupon_Success() {
        Coupon coupon = new Coupon("SUMMER10", DiscountType.PERCENTAGE, new BigDecimal("10.00"),
                new BigDecimal("200.00"), new BigDecimal("100.00"),
                Instant.now().minus(5, ChronoUnit.DAYS), Instant.now().plus(30, ChronoUnit.DAYS), 500);

        when(couponRepository.findByCodeIgnoreCaseAndActiveTrue("SUMMER10")).thenReturn(Optional.of(coupon));

        ApplyCouponRequest request = new ApplyCouponRequest("SUMMER10", new BigDecimal("500.00"));
        ApplyCouponResponse response = couponService.validateAndApplyCoupon(request);

        assertNotNull(response);
        assertTrue(response.isValid());
        // 10% of 500 = 50.00
        assertEquals(new BigDecimal("50.00"), response.getDiscountAmount());
        assertEquals(new BigDecimal("450.00"), response.getRevisedTotalAmount());
    }

    @Test
    @DisplayName("Should reject expired coupon")
    void testValidateCoupon_Expired() {
        Coupon expired = new Coupon("OLDPROMO", DiscountType.FIXED_AMOUNT, new BigDecimal("25.00"),
                BigDecimal.ZERO, null,
                Instant.now().minus(60, ChronoUnit.DAYS), Instant.now().minus(10, ChronoUnit.DAYS), 100);

        when(couponRepository.findByCodeIgnoreCaseAndActiveTrue("OLDPROMO")).thenReturn(Optional.of(expired));

        ApplyCouponRequest request = new ApplyCouponRequest("OLDPROMO", new BigDecimal("300.00"));
        ApplyCouponResponse response = couponService.validateAndApplyCoupon(request);

        assertNotNull(response);
        assertFalse(response.isValid());
        assertEquals(BigDecimal.ZERO, response.getDiscountAmount());
    }

    @Test
    @DisplayName("Should reject coupon when booking amount is below minimum threshold")
    void testValidateCoupon_BelowMinSpend() {
        Coupon coupon = new Coupon("BIGSPENDER", DiscountType.FIXED_AMOUNT, new BigDecimal("100.00"),
                new BigDecimal("1000.00"), null,
                Instant.now().minus(1, ChronoUnit.DAYS), Instant.now().plus(30, ChronoUnit.DAYS), 100);

        when(couponRepository.findByCodeIgnoreCaseAndActiveTrue("BIGSPENDER")).thenReturn(Optional.of(coupon));

        ApplyCouponRequest request = new ApplyCouponRequest("BIGSPENDER", new BigDecimal("400.00"));
        ApplyCouponResponse response = couponService.validateAndApplyCoupon(request);

        assertNotNull(response);
        assertFalse(response.isValid());
        assertEquals(BigDecimal.ZERO, response.getDiscountAmount());
    }
}
