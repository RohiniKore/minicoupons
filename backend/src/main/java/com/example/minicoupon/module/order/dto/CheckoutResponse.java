package com.example.minicoupon.module.order.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutResponse {
    private UUID id;
    private String couponCode;
    private BigDecimal cartAmount;
    private BigDecimal discountApplied;
    private BigDecimal finalAmount;
    private Instant usedAt;
}
