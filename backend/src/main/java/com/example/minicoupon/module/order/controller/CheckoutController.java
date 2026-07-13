package com.example.minicoupon.module.order.controller;

import com.example.minicoupon.module.order.dto.CheckoutRequest;
import com.example.minicoupon.module.order.dto.CheckoutResponse;
import com.example.minicoupon.module.order.entity.CouponUsage;
import com.example.minicoupon.module.order.mapper.CouponUsageMapper;
import com.example.minicoupon.module.order.service.CheckoutService;
import com.example.minicoupon.module.user.entity.User;
import com.example.minicoupon.module.user.service.UserService;
import com.example.minicoupon.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;
    private final UserService userService;
    private final CouponUsageMapper couponUsageMapper;

    @PostMapping("/checkout")
    public ApiResponse<CheckoutResponse> checkout(
            @Valid @RequestBody CheckoutRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        CouponUsage usage = checkoutService.checkout(request.getCouponCode(), request.getCartAmount(), user);
        CheckoutResponse response = couponUsageMapper.toResponse(usage);
        return ApiResponse.success(response);
    }
}
