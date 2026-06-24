package com.ecommerce.service;

import com.ecommerce.dto.request.CouponRequest;
import com.ecommerce.entity.Coupon;
import com.ecommerce.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository repository;

    @Override
    public Coupon create(CouponRequest request) {

        Coupon coupon = Coupon.builder()
                .code(request.getCode())
                .discountType(request.getDiscountType())
                .discountValue(request.getDiscountValue())
                .expiryDate(request.getExpiryDate())
                .build();

        return repository.save(coupon);
    }

    @Override
    public List<Coupon> getAll() {
        return repository.findAll();
    }
}