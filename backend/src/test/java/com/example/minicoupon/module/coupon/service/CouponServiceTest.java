package com.example.minicoupon.module.coupon.service;

import com.example.minicoupon.module.coupon.entity.Coupon;
import com.example.minicoupon.module.coupon.entity.CouponType;
import com.example.minicoupon.module.coupon.repository.CouponRepository;
import com.example.minicoupon.module.order.repository.CouponUsageRepository;
import com.example.minicoupon.module.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private CouponUsageRepository couponUsageRepository;

    @InjectMocks
    private CouponService couponService;

    private User testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .role("USER")
                .build();
    }

    @Test
    void testFlatDiscountLargerThanCart() {
        Coupon coupon = Coupon.builder()
                .id(UUID.randomUUID())
                .code("FLAT200")
                .type(CouponType.FLAT)
                .value(new BigDecimal("200.00"))
                .minOrderValue(new BigDecimal("50.00"))
                .active(true)
                .validFrom(LocalDate.now().minusDays(1))
                .validTo(LocalDate.now().plusDays(1))
                .totalUsageLimit(10)
                .perUserLimit(2)
                .build();

        // Cart is 150.00 (less than 200.00 FLAT discount)
        BigDecimal cartAmount = new BigDecimal("150.00");
        when(couponUsageRepository.countByCouponId(coupon.getId())).thenReturn(0L);
        when(couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), testUser.getId())).thenReturn(0L);

        CouponValidationResult result = couponService.validateCoupon(coupon, testUser, cartAmount);

        assertTrue(result.isValid());
        assertEquals(new BigDecimal("150.00"), result.getDiscount());
        assertEquals(new BigDecimal("0.00"), result.getFinalAmount());
    }

    @Test
    void testPercentageDiscountCapped() {
        Coupon coupon = Coupon.builder()
                .id(UUID.randomUUID())
                .code("PERCENT10")
                .type(CouponType.PERCENTAGE)
                .value(new BigDecimal("10.00")) // 10%
                .minOrderValue(new BigDecimal("100.00"))
                .maxDiscountCap(new BigDecimal("50.00")) // Cap is 50.00
                .active(true)
                .validFrom(LocalDate.now().minusDays(1))
                .validTo(LocalDate.now().plusDays(1))
                .totalUsageLimit(100)
                .perUserLimit(5)
                .build();

        // Cart is 1000.00 (10% is 100.00, which exceeds cap of 50.00)
        BigDecimal cartAmount = new BigDecimal("1000.00");
        when(couponUsageRepository.countByCouponId(coupon.getId())).thenReturn(0L);
        when(couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), testUser.getId())).thenReturn(0L);

        CouponValidationResult result = couponService.validateCoupon(coupon, testUser, cartAmount);

        assertTrue(result.isValid());
        assertEquals(new BigDecimal("50.00"), result.getDiscount());
        assertEquals(new BigDecimal("950.00"), result.getFinalAmount());
    }

    @Test
    void testInactiveCoupon() {
        Coupon coupon = Coupon.builder()
                .id(UUID.randomUUID())
                .code("INACTIVE")
                .type(CouponType.FLAT)
                .value(new BigDecimal("10.00"))
                .minOrderValue(new BigDecimal("50.00"))
                .active(false) // Inactive
                .validFrom(LocalDate.now().minusDays(1))
                .validTo(LocalDate.now().plusDays(1))
                .totalUsageLimit(10)
                .perUserLimit(2)
                .build();

        CouponValidationResult result = couponService.validateCoupon(coupon, testUser, new BigDecimal("100.00"));

        assertFalse(result.isValid());
        assertEquals("Coupon is not active", result.getReason());
    }

    @Test
    void testTotalUsageLimitBoundary() {
        Coupon coupon = Coupon.builder()
                .id(UUID.randomUUID())
                .code("LIMITTEST")
                .type(CouponType.FLAT)
                .value(new BigDecimal("10.00"))
                .minOrderValue(new BigDecimal("50.00"))
                .active(true)
                .validFrom(LocalDate.now().minusDays(1))
                .validTo(LocalDate.now().plusDays(1))
                .totalUsageLimit(5)
                .perUserLimit(2)
                .build();

        // Under limit (4 usages)
        when(couponUsageRepository.countByCouponId(coupon.getId())).thenReturn(4L);
        when(couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), testUser.getId())).thenReturn(0L);
        CouponValidationResult resultSuccess = couponService.validateCoupon(coupon, testUser, new BigDecimal("100.00"));
        assertTrue(resultSuccess.isValid());

        // At limit (5 usages)
        when(couponUsageRepository.countByCouponId(coupon.getId())).thenReturn(5L);
        CouponValidationResult resultFail = couponService.validateCoupon(coupon, testUser, new BigDecimal("100.00"));
        assertFalse(resultFail.isValid());
        assertEquals("Coupon usage limit reached", resultFail.getReason());
    }

    @Test
    void testPerUserLimitReached() {
        Coupon coupon = Coupon.builder()
                .id(UUID.randomUUID())
                .code("USERLIMIT")
                .type(CouponType.FLAT)
                .value(new BigDecimal("10.00"))
                .minOrderValue(new BigDecimal("50.00"))
                .active(true)
                .validFrom(LocalDate.now().minusDays(1))
                .validTo(LocalDate.now().plusDays(1))
                .totalUsageLimit(100)
                .perUserLimit(1)
                .build();

        // Total usage is 5, but user usage is 1 (perUserLimit is 1)
        when(couponUsageRepository.countByCouponId(coupon.getId())).thenReturn(5L);
        when(couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), testUser.getId())).thenReturn(1L);

        CouponValidationResult result = couponService.validateCoupon(coupon, testUser, new BigDecimal("100.00"));

        assertFalse(result.isValid());
        assertEquals("You have already used this coupon the maximum number of times", result.getReason());
    }

    @Test
    void testBestCouponTieBreak() {
        // Two coupons producing same discount of 50.00
        // Coupon 1: FLAT 50, min order 100
        Coupon coupon1 = Coupon.builder()
                .id(UUID.randomUUID())
                .code("C1_FLAT")
                .type(CouponType.FLAT)
                .value(new BigDecimal("50.00"))
                .minOrderValue(new BigDecimal("100.00"))
                .active(true)
                .validFrom(LocalDate.now().minusDays(1))
                .validTo(LocalDate.now().plusDays(1))
                .totalUsageLimit(10)
                .perUserLimit(2)
                .build();

        // Coupon 2: FLAT 50, min order 80 (should be preferred as tie-breaker)
        Coupon coupon2 = Coupon.builder()
                .id(UUID.randomUUID())
                .code("C2_FLAT_BETTER")
                .type(CouponType.FLAT)
                .value(new BigDecimal("50.00"))
                .minOrderValue(new BigDecimal("80.00"))
                .active(true)
                .validFrom(LocalDate.now().minusDays(1))
                .validTo(LocalDate.now().plusDays(1))
                .totalUsageLimit(10)
                .perUserLimit(2)
                .build();

        when(couponRepository.findAllByActive(true)).thenReturn(Arrays.asList(coupon1, coupon2));
        when(couponUsageRepository.countByCouponId(coupon1.getId())).thenReturn(0L);
        when(couponUsageRepository.countByCouponId(coupon2.getId())).thenReturn(0L);
        when(couponUsageRepository.countByCouponIdAndUserId(coupon1.getId(), testUser.getId())).thenReturn(0L);
        when(couponUsageRepository.countByCouponIdAndUserId(coupon2.getId(), testUser.getId())).thenReturn(0L);

        Optional<CouponService.CouponWithResult> bestOpt = couponService.findBestCoupon(testUser, new BigDecimal("150.00"));

        assertTrue(bestOpt.isPresent());
        assertEquals("C2_FLAT_BETTER", bestOpt.get().getCoupon().getCode());
    }

    @Test
    void testBestCouponNoApplicable() {
        when(couponRepository.findAllByActive(true)).thenReturn(Arrays.asList());

        Optional<CouponService.CouponWithResult> bestOpt = couponService.findBestCoupon(testUser, new BigDecimal("100.00"));

        assertFalse(bestOpt.isPresent());
    }
}
