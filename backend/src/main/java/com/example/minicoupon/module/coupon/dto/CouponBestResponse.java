package com.example.minicoupon.module.coupon.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponBestResponse {
    private boolean hasCoupon;
    private String couponCode;
    private BigDecimal discount;
    private BigDecimal finalAmount;
    private String message;
}
