package com.example.minicoupon.module.coupon.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponBestRequest {
    @NotNull(message = "Cart amount is required")
    @Positive(message = "Cart amount must be greater than zero")
    private BigDecimal cartAmount;
}
