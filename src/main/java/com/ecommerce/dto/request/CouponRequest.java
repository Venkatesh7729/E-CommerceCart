package com.ecommerce.dto.request;

import com.ecommerce.enums.DiscountType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CouponRequest {

    private String code;

    @NotNull
    private DiscountType discountType;

    @NotNull
    private Double discountValue;

    @NotNull
    private LocalDate expiryDate;
}