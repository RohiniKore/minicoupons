package com.example.minicoupon.module.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {
    @NotBlank(message = "Coupon code is required")
    private String couponCode;

    @NotNull(message = "Cart amount is required")
    @Positive(message = "Cart amount must be greater than zero")
    private BigDecimal cartAmount;
}
