package com.ecommerce.service;

import com.ecommerce.dto.request.CouponRequest;
import com.ecommerce.entity.Coupon;

import java.util.List;

public interface CouponService {

    Coupon create(CouponRequest request);

    List<Coupon> getAll();
}