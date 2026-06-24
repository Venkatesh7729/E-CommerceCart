package com.ecommerce.controller;

import com.ecommerce.dto.request.AddToCartRequest;
import com.ecommerce.dto.request.ApplyCouponRequest;
import com.ecommerce.dto.request.UpdateCartItemRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.CartResponse;
import com.ecommerce.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<CartResponse>>
    addToCart(
            @Valid @RequestBody
            AddToCartRequest request) {

        return ResponseEntity.status(
                        HttpStatus.CREATED)
                .body(
                        ApiResponse.<CartResponse>builder()
                                .success(true)
                                .message("Product added to cart")
                                .data(
                                        cartService.addToCart(
                                                request))
                                .build()
                );
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<CartResponse>>
    updateCart(
            @Valid @RequestBody
            UpdateCartItemRequest request) {

        return ResponseEntity.ok(
                ApiResponse.<CartResponse>builder()
                        .success(true)
                        .message("Cart updated")
                        .data(
                                cartService
                                        .updateCartItem(
                                                request))
                        .build()
        );
    }

    @DeleteMapping("/delete_cartItem/{cartItemId}")
    public ResponseEntity<ApiResponse<String>>
    removeItem(
            @PathVariable Long cartItemId) {

        cartService.removeCartItem(cartItemId);

        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .success(true)
                        .message("Item removed")
                        .data("SUCCESS")
                        .build()
        );
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<CartResponse>>
    getCart(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                ApiResponse.<CartResponse>builder()
                        .success(true)
                        .message("Cart fetched")
                        .data(
                                cartService.getCart(
                                        userId))
                        .build()
        );
    }

    @PostMapping("/{userId}/coupon")
    public ResponseEntity<ApiResponse<CartResponse>>
    applyCoupon(
            @PathVariable Long userId,
            @RequestBody
            ApplyCouponRequest request) {

        return ResponseEntity.ok(
                ApiResponse.<CartResponse>builder()
                        .success(true)
                        .message("Coupon applied")
                        .data(
                                cartService.applyCoupon(
                                        userId,
                                        request))
                        .build()
        );
    }
}