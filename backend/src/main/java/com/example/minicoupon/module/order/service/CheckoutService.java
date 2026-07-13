package com.example.minicoupon.module.order.service;

import com.example.minicoupon.exception.CouponNotFoundException;
import com.example.minicoupon.exception.CouponUsageLimitExceededException;
import com.example.minicoupon.exception.CouponValidationException;
import com.example.minicoupon.module.coupon.entity.Coupon;
import com.example.minicoupon.module.coupon.repository.CouponRepository;
import com.example.minicoupon.module.coupon.service.CouponService;
import com.example.minicoupon.module.coupon.service.CouponValidationResult;
import com.example.minicoupon.module.order.entity.CouponUsage;
import com.example.minicoupon.module.order.repository.CouponUsageRepository;
import com.example.minicoupon.module.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final CouponService couponService;

    @Transactional
    public CouponUsage checkout(String couponCode, BigDecimal cartAmount, User user) {
        Coupon coupon = couponRepository.findWithLockByCode(couponCode)
                .orElseThrow(() -> new CouponNotFoundException("Coupon code not found"));

        CouponValidationResult result = couponService.validateCoupon(coupon, user, cartAmount);

        if (!result.isValid()) {
            String reason = result.getReason();
            if (reason.contains("limit reached") || reason.contains("maximum number of times")) {
                throw new CouponUsageLimitExceededException("Coupon usage limit was reached by a concurrent request");
            }
            throw new CouponValidationException(reason);
        }

        CouponUsage usage = CouponUsage.builder()
                .coupon(coupon)
                .user(user)
                .cartAmount(cartAmount)
                .discountApplied(result.getDiscount())
                .finalAmount(result.getFinalAmount())
                .build();

        return couponUsageRepository.save(usage);
    }
}
