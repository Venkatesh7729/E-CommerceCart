package com.ecommerce.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.dto.request.CouponRequest;
import com.ecommerce.entity.Coupon;
import com.ecommerce.service.CouponService;

import lombok.*;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService service;

    @PostMapping
    public Coupon create(
            @RequestBody CouponRequest request) {

        return service.create(request);
    }

    @GetMapping
    public List<Coupon> getAll() {

        return service.getAll();
    }
}
