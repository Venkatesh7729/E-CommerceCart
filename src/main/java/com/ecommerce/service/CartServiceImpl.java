package com.ecommerce.service;

import com.ecommerce.dto.request.AddToCartRequest;
import com.ecommerce.dto.request.ApplyCouponRequest;
import com.ecommerce.dto.request.UpdateCartItemRequest;
import com.ecommerce.dto.response.CartItemResponse;
import com.ecommerce.dto.response.CartResponse;
import com.ecommerce.entity.*;
import com.ecommerce.enums.DiscountType;
import com.ecommerce.exception.CouponExpiredException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CouponRepository couponRepository;

    @Override
    public CartResponse addToCart(AddToCartRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        CartItem existingItem = cart.getItems()
                .stream()
                .filter(item ->
                        item.getProduct().getId()
                                .equals(product.getId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {

            existingItem.setQuantity(
                    existingItem.getQuantity()
                            + request.getQuantity());

            cartItemRepository.save(existingItem);

        } else {

            CartItem item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.getQuantity())
                    .build();

            cart.getItems().add(item);

            cartItemRepository.save(item);
        }

        return buildCartResponse(cart);
    }

    @Override
    public CartResponse updateCartItem(
            UpdateCartItemRequest request) {

        CartItem item = cartItemRepository.findById(
                        request.getCartItemId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart Item not found"));

        item.setQuantity(request.getQuantity());

        cartItemRepository.save(item);

        return buildCartResponse(item.getCart());
    }

    @Override
    public void removeCartItem(Long cartItemId) {

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart Item not found"));

        cartItemRepository.delete(item);
    }

    @Override
    public CartResponse getCart(Long userId) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart not found"));

        return buildCartResponse(cart);
    }

    @Override
    public CartResponse applyCoupon(
            Long userId,
            ApplyCouponRequest request) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart not found"));

        Coupon coupon = couponRepository
                .findById(request.getCouponCode())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Coupon not found"));

        if (coupon.getExpiryDate()
                .isBefore(LocalDate.now())) {

            throw new CouponExpiredException(
                    "Coupon expired");
        }

        cart.setAppliedCoupon(coupon.getCode());

        cartRepository.save(cart);

        return buildCartResponse(cart);
    }

    private CartResponse buildCartResponse(Cart cart) {

        List<CartItemResponse> itemResponses =
                new ArrayList<>();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {

            BigDecimal subtotal =
                    item.getProduct()
                            .getPrice()
                            .multiply(BigDecimal.valueOf(
                                    item.getQuantity()));

            totalAmount = totalAmount.add(subtotal);

            itemResponses.add(
                    CartItemResponse.builder()
                            .productId(item.getProduct().getId())
                            .productName(item.getProduct().getName())
                            .quantity(item.getQuantity())
                            .price(item.getProduct().getPrice())
                            .subTotal(subtotal)
                            .build()
            );
        }

        BigDecimal discount = calculateDiscount(
                cart.getAppliedCoupon(),
                totalAmount);

        BigDecimal finalAmount =
                totalAmount.subtract(discount);

        return CartResponse.builder()
                .cartId(cart.getId())
                .userId(cart.getUser().getId())
                .items(itemResponses)
                .couponCode(cart.getAppliedCoupon())
                .totalAmount(totalAmount)
                .discount(discount)
                .finalAmount(finalAmount)
                .build();
    }

    private BigDecimal calculateDiscount(
            String couponCode,
            BigDecimal totalAmount) {

        if (couponCode == null) {
            return BigDecimal.ZERO;
        }

        Coupon coupon =
                couponRepository.findById(couponCode)
                        .orElse(null);

        if (coupon == null) {
            return BigDecimal.ZERO;
        }

        if (coupon.getDiscountType()
                == DiscountType.PERCENTAGE) {

            return totalAmount.multiply(
                    BigDecimal.valueOf(
                            coupon.getDiscountValue()))
                    .divide(BigDecimal.valueOf(100));
        }

        return BigDecimal.valueOf(
                coupon.getDiscountValue());
    }
}