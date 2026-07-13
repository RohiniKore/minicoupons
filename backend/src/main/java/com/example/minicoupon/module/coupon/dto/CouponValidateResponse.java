package com.example.minicoupon.module.coupon.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponValidateResponse {
    private boolean valid;
    private String reason;
    private BigDecimal discount;
    private BigDecimal finalAmount;
}
