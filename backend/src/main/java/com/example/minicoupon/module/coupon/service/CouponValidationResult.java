package com.example.minicoupon.module.coupon.service;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class CouponValidationResult {
    private final boolean valid;
    private final String reason;
    private final BigDecimal discount;
    private final BigDecimal finalAmount;
}
