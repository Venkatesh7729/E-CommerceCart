package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

    private Long cartId;

    private Long userId;

    private List<CartItemResponse> items;

    private String couponCode;

    private BigDecimal totalAmount;

    private BigDecimal discount;

    private BigDecimal finalAmount;
}