package com.example.minicoupon.module.coupon.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponUsageDetailResponse {
    private String couponCode;
    private long totalUsage;
    private int totalLimit;
    private long userUsage;
    private int userLimit;
    private long remainingUsesForUser;
}
