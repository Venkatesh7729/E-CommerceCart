package com.ecommerce.service;

import com.ecommerce.dto.request.AddToCartRequest;
import com.ecommerce.dto.request.ApplyCouponRequest;
import com.ecommerce.dto.request.UpdateCartItemRequest;
import com.ecommerce.dto.response.CartResponse;

public interface CartService {

    CartResponse addToCart(AddToCartRequest request);

    CartResponse updateCartItem(UpdateCartItemRequest request);

    void removeCartItem(Long cartItemId);

    CartResponse getCart(Long userId);

    CartResponse applyCoupon(Long userId,
                             ApplyCouponRequest request);
}