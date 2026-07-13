package com.example.minicoupon.module.coupon.mapper;

import com.example.minicoupon.module.coupon.dto.CouponRequest;
import com.example.minicoupon.module.coupon.dto.CouponResponse;
import com.example.minicoupon.module.coupon.entity.Coupon;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CouponMapper {
    Coupon toEntity(CouponRequest request);

    CouponResponse toResponse(Coupon coupon);

    void updateEntity(CouponRequest request, @MappingTarget Coupon coupon);
}
