package com.example.minicoupon.exception;

public class CouponValidationException extends RuntimeException {
    public CouponValidationException(String message) {
        super(message);
    }
}
