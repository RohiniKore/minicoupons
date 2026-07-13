package com.example.minicoupon.module.coupon.dto;

import com.example.minicoupon.module.coupon.entity.CouponType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponRequest {
    @NotBlank(message = "Coupon code is required")
    @Size(min = 2, max = 20, message = "Coupon code must be between 2 and 20 characters")
    private String code;

    @NotNull(message = "Coupon type is required")
    private CouponType type;

    @NotNull(message = "Coupon value is required")
    @Positive(message = "Coupon value must be positive")
    private BigDecimal value;

    @NotNull(message = "Minimum order value is required")
    @PositiveOrZero(message = "Minimum order value must be positive or zero")
    private BigDecimal minOrderValue;

    private BigDecimal maxDiscountCap;

    @NotNull(message = "Valid from date is required")
    private LocalDate validFrom;

    @NotNull(message = "Valid to date is required")
    private LocalDate validTo;

    @NotNull(message = "Total usage limit is required")
    @Min(value = 1, message = "Total usage limit must be at least 1")
    private Integer totalUsageLimit;

    @NotNull(message = "Per user limit is required")
    @Min(value = 1, message = "Per user limit must be at least 1")
    private Integer perUserLimit;

    @NotNull(message = "Active flag is required")
    private Boolean active;
}
