package com.example.minicoupon.module.coupon.service;

import com.example.minicoupon.exception.CouponNotFoundException;
import com.example.minicoupon.module.coupon.entity.Coupon;
import com.example.minicoupon.module.coupon.entity.CouponType;
import com.example.minicoupon.module.coupon.repository.CouponRepository;
import com.example.minicoupon.module.order.repository.CouponUsageRepository;
import com.example.minicoupon.module.user.entity.User;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;

    public Coupon createCoupon(Coupon coupon) {
        return couponRepository.save(coupon);
    }

    public List<Coupon> getAllCoupons() {
        return couponRepository.findAll();
    }

    public Coupon getCouponById(UUID id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new CouponNotFoundException("Coupon code not found"));
    }

    public Coupon getCouponByCode(String code) {
        return couponRepository.findByCode(code)
                .orElseThrow(() -> new CouponNotFoundException("Coupon code not found"));
    }

    public Coupon updateCoupon(UUID id, Coupon updatedDetails) {
        Coupon coupon = getCouponById(id);
        coupon.setCode(updatedDetails.getCode());
        coupon.setType(updatedDetails.getType());
        coupon.setValue(updatedDetails.getValue());
        coupon.setMinOrderValue(updatedDetails.getMinOrderValue());
        coupon.setMaxDiscountCap(updatedDetails.getMaxDiscountCap());
        coupon.setValidFrom(updatedDetails.getValidFrom());
        coupon.setValidTo(updatedDetails.getValidTo());
        coupon.setTotalUsageLimit(updatedDetails.getTotalUsageLimit());
        coupon.setPerUserLimit(updatedDetails.getPerUserLimit());
        coupon.setActive(updatedDetails.getActive());
        return couponRepository.save(coupon);
    }

    public void softDeleteCoupon(UUID id) {
        Coupon coupon = getCouponById(id);
        coupon.setActive(false);
        couponRepository.save(coupon);
    }

    public CouponValidationResult validateCoupon(Coupon coupon, User user, BigDecimal cartAmount) {
        if (Boolean.FALSE.equals(coupon.getActive())) {
            return buildInvalidResult("Coupon is not active");
        }

        LocalDate today = LocalDate.now();
        if (today.isBefore(coupon.getValidFrom())) {
            return buildInvalidResult("Coupon is not yet valid");
        }
        if (today.isAfter(coupon.getValidTo())) {
            return buildInvalidResult("Coupon has expired");
        }

        if (cartAmount.compareTo(coupon.getMinOrderValue()) < 0) {
            return buildInvalidResult("Minimum order value not met");
        }

        long totalUsages = couponUsageRepository.countByCouponId(coupon.getId());
        if (totalUsages >= coupon.getTotalUsageLimit()) {
            return buildInvalidResult("Coupon usage limit reached");
        }

        long userUsages = couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), user.getId());
        if (userUsages >= coupon.getPerUserLimit()) {
            return buildInvalidResult("You have already used this coupon the maximum number of times");
        }

        BigDecimal discount = computeDiscountAmount(coupon, cartAmount);
        BigDecimal finalAmount = cartAmount.subtract(discount).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        return CouponValidationResult.builder()
                .valid(true)
                .reason("Coupon is valid")
                .discount(discount)
                .finalAmount(finalAmount)
                .build();
    }

    public BigDecimal computeDiscountAmount(Coupon coupon, BigDecimal cartAmount) {
        BigDecimal discount = BigDecimal.ZERO;
        if (coupon.getType() == CouponType.FLAT) {
            discount = coupon.getValue().min(cartAmount);
        } else if (coupon.getType() == CouponType.PERCENTAGE) {
            discount = cartAmount.multiply(coupon.getValue().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
            if (coupon.getMaxDiscountCap() != null) {
                discount = discount.min(coupon.getMaxDiscountCap());
            }
        }
        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    private CouponValidationResult buildInvalidResult(String reason) {
        return CouponValidationResult.builder()
                .valid(false)
                .reason(reason)
                .discount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                .finalAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                .build();
    }

    public Optional<CouponWithResult> findBestCoupon(User user, BigDecimal cartAmount) {
        List<Coupon> activeCoupons = couponRepository.findAllByActive(true);

        return activeCoupons.stream()
                .map(coupon -> {
                    CouponValidationResult result = validateCoupon(coupon, user, cartAmount);
                    return new CouponWithResult(coupon, result);
                })
                .filter(cr -> cr.getResult().isValid())
                .max((cr1, cr2) -> {
                    int discountCompare = cr1.getResult().getDiscount().compareTo(cr2.getResult().getDiscount());
                    if (discountCompare != 0) {
                        return discountCompare;
                    }
                    return cr2.getCoupon().getMinOrderValue().compareTo(cr1.getCoupon().getMinOrderValue());
                });
    }

    @RequiredArgsConstructor
    @Getter
    public static class CouponWithResult {
        private final Coupon coupon;
        private final CouponValidationResult result;
    }
}
