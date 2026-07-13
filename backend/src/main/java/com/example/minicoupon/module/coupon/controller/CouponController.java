package com.example.minicoupon.module.coupon.controller;

import com.example.minicoupon.module.coupon.dto.*;
import com.example.minicoupon.module.coupon.entity.Coupon;
import com.example.minicoupon.module.coupon.mapper.CouponMapper;
import com.example.minicoupon.module.coupon.service.CouponService;
import com.example.minicoupon.module.coupon.service.CouponValidationResult;
import com.example.minicoupon.module.order.repository.CouponUsageRepository;
import com.example.minicoupon.module.user.entity.User;
import com.example.minicoupon.module.user.service.UserService;
import com.example.minicoupon.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;
    private final CouponMapper couponMapper;
    private final UserService userService;
    private final CouponUsageRepository couponUsageRepository;

    @PostMapping
    public ApiResponse<CouponResponse> createCoupon(@Valid @RequestBody CouponRequest request) {
        Coupon coupon = couponMapper.toEntity(request);
        Coupon saved = couponService.createCoupon(coupon);
        return ApiResponse.success(couponMapper.toResponse(saved));
    }

    @GetMapping
    public ApiResponse<List<CouponResponse>> getAllCoupons() {
        List<CouponResponse> list = couponService.getAllCoupons().stream()
                .map(couponMapper::toResponse)
                .collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @PutMapping("/{id}")
    public ApiResponse<CouponResponse> updateCoupon(
            @PathVariable UUID id,
            @Valid @RequestBody CouponRequest request) {
        Coupon details = couponMapper.toEntity(request);
        Coupon updated = couponService.updateCoupon(id, details);
        return ApiResponse.success(couponMapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteCoupon(@PathVariable UUID id) {
        couponService.softDeleteCoupon(id);
        return ApiResponse.success("Coupon soft-deleted successfully");
    }

    @PostMapping("/validate")
    public ApiResponse<CouponValidateResponse> validateCoupon(
            @Valid @RequestBody CouponValidateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Coupon coupon = couponService.getCouponByCode(request.getCouponCode());
        CouponValidationResult result = couponService.validateCoupon(coupon, user, request.getCartAmount());

        CouponValidateResponse response = CouponValidateResponse.builder()
                .valid(result.isValid())
                .reason(result.isValid() ? null : result.getReason())
                .discount(result.getDiscount())
                .finalAmount(result.getFinalAmount())
                .build();

        return ApiResponse.success(response);
    }

    @PostMapping("/best")
    public ApiResponse<CouponBestResponse> getBestCoupon(
            @Valid @RequestBody CouponBestRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Optional<CouponService.CouponWithResult> bestOpt = couponService.findBestCoupon(user, request.getCartAmount());

        if (bestOpt.isEmpty()) {
            CouponBestResponse response = CouponBestResponse.builder()
                    .hasCoupon(false)
                    .couponCode(null)
                    .discount(BigDecimal.ZERO.setScale(2, java.math.RoundingMode.HALF_UP))
                    .finalAmount(request.getCartAmount().setScale(2, java.math.RoundingMode.HALF_UP))
                    .message("no applicable coupon")
                    .build();
            return ApiResponse.success(response);
        }

        CouponService.CouponWithResult cr = bestOpt.get();
        CouponBestResponse response = CouponBestResponse.builder()
                .hasCoupon(true)
                .couponCode(cr.getCoupon().getCode())
                .discount(cr.getResult().getDiscount())
                .finalAmount(cr.getResult().getFinalAmount())
                .message("success")
                .build();

        return ApiResponse.success(response);
    }

    @GetMapping("/{code}/usage")
    public ApiResponse<CouponUsageDetailResponse> getCouponUsage(
            @PathVariable String code,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Coupon coupon = couponService.getCouponByCode(code);

        long totalUsage = couponUsageRepository.countByCouponId(coupon.getId());
        long userUsage = couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), user.getId());

        long remainingForUser = Math.max(0, coupon.getPerUserLimit() - userUsage);
        long remainingTotal = Math.max(0, coupon.getTotalUsageLimit() - totalUsage);
        long remainingUses = Math.min(remainingForUser, remainingTotal);

        CouponUsageDetailResponse response = CouponUsageDetailResponse.builder()
                .couponCode(coupon.getCode())
                .totalUsage(totalUsage)
                .totalLimit(coupon.getTotalUsageLimit())
                .userUsage(userUsage)
                .userLimit(coupon.getPerUserLimit())
                .remainingUsesForUser(remainingUses)
                .build();

        return ApiResponse.success(response);
    }
}
