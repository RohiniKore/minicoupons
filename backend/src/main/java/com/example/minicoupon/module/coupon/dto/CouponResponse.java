package com.example.minicoupon.module.coupon.dto;

import com.example.minicoupon.module.coupon.entity.CouponType;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponResponse {
    private UUID id;
    private String code;
    private CouponType type;
    private BigDecimal value;
    private BigDecimal minOrderValue;
    private BigDecimal maxDiscountCap;
    private LocalDate validFrom;
    private LocalDate validTo;
    private Integer totalUsageLimit;
    private Integer perUserLimit;
    private Boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
