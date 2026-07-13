package com.example.minicoupon.module.order.mapper;

import com.example.minicoupon.module.order.dto.CheckoutResponse;
import com.example.minicoupon.module.order.entity.CouponUsage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CouponUsageMapper {
    @Mapping(target = "couponCode", source = "coupon.code")
    CheckoutResponse toResponse(CouponUsage usage);
}
