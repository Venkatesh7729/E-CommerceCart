package com.ecommerce.service;

import com.ecommerce.dto.request.CheckoutRequest;
import com.ecommerce.dto.response.OrderItemResponse;
import com.ecommerce.dto.response.OrderSummaryResponse;
import com.ecommerce.dto.response.PaginatedResponse;
import com.ecommerce.entity.*;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.CartEmptyException;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.PaymentFailedException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import com.ecommerce.util.PaymentSimulator;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CouponRepository couponRepository;
    private final PaymentSimulator paymentSimulator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderSummaryResponse checkout(
            CheckoutRequest request) {

        Cart cart = cartRepository.findByUserId(
                        request.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new CartEmptyException(
                    "Cart is empty");
        }

        validateInventory(cart);

        BigDecimal totalAmount =
                calculateFinalAmount(cart);

        Order order = Order.builder()
                .user(cart.getUser())
                .totalAmount(totalAmount)
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        order = orderRepository.save(order);

        List<OrderItem> orderItems =
                createOrderItems(cart, order);

        orderItemRepository.saveAll(orderItems);

        order.setItems(orderItems);

        PaymentStatus paymentStatus =
                paymentSimulator.processPayment();

        if (paymentStatus == PaymentStatus.FAILED) {

            order.setStatus(OrderStatus.FAILED);

            orderRepository.save(order);

            throw new PaymentFailedException(
                    "Payment failed. Order cancelled.");
        }

        reduceInventory(cart);

        order.setStatus(OrderStatus.COMPLETED);

        orderRepository.save(order);

        cart.getItems().clear();

        cart.setAppliedCoupon(null);

        cartRepository.save(cart);

        return buildOrderSummary(order);
    }

    @Override
    public OrderSummaryResponse getOrderSummary(
            Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"));

        return buildOrderSummary(order);
    }

    private void validateInventory(Cart cart) {

        for (CartItem item : cart.getItems()) {

            Product product = item.getProduct();

            if (product.getStockQuantity()
                    < item.getQuantity()) {

                throw new InsufficientStockException(
                        product.getName()
                                + " stock unavailable");
            }
        }
    }

    private void reduceInventory(Cart cart) {

        for (CartItem item : cart.getItems()) {

            Product product = item.getProduct();

            product.setStockQuantity(
                    product.getStockQuantity()
                            - item.getQuantity());

            productRepository.save(product);
        }
    }

    private List<OrderItem> createOrderItems(
            Cart cart,
            Order order) {

        List<OrderItem> orderItems =
                new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {

            OrderItem orderItem =
                    OrderItem.builder()
                            .order(order)
                            .product(cartItem.getProduct())
                            .quantity(cartItem.getQuantity())
                            .price(
                                    cartItem.getProduct()
                                            .getPrice())
                            .build();

            orderItems.add(orderItem);
        }

        return orderItems;
    }

    private BigDecimal calculateFinalAmount(
            Cart cart) {

        BigDecimal total =
                cart.getItems()
                        .stream()
                        .map(item ->
                                item.getProduct()
                                        .getPrice()
                                        .multiply(
                                                BigDecimal.valueOf(
                                                        item.getQuantity())))
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add);

        if (cart.getAppliedCoupon() == null) {
            return total;
        }

        Coupon coupon =
                couponRepository.findById(
                                cart.getAppliedCoupon())
                        .orElse(null);

        if (coupon == null) {
            return total;
        }

        switch (coupon.getDiscountType()) {

            case PERCENTAGE:

                BigDecimal discount =
                        total.multiply(
                                BigDecimal.valueOf(
                                        coupon.getDiscountValue()))
                                .divide(
                                        BigDecimal.valueOf(100));

                return total.subtract(discount);

            case FLAT:

                return total.subtract(
                        BigDecimal.valueOf(
                                coupon.getDiscountValue()));

            default:
                return total;
        }
    }

    private OrderSummaryResponse buildOrderSummary(
            Order order) {

        List<OrderItemResponse> items =
                new ArrayList<>();

        for (OrderItem item : order.getItems()) {

            items.add(
                    OrderItemResponse.builder()
                            .productName(
                                    item.getProduct()
                                            .getName())
                            .quantity(
                                    item.getQuantity())
                            .price(
                                    item.getPrice())
                            .build()
            );
        }

        return OrderSummaryResponse.builder()
                .orderId(order.getId())
                .userId(order.getUser().getId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
    
    
    @Override
    public PaginatedResponse<OrderSummaryResponse>
    getOrderHistory(Long userId,
                    int page,
                    int size) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("createdAt")
                                .descending());

        Page<Order> orderPage =
                orderRepository.findByUserId(
                        userId,
                        pageable);

        List<OrderSummaryResponse> responses =
                orderPage.getContent()
                        .stream()
                        .map(this::buildOrderSummary)
                        .toList();

        return PaginatedResponse
                .<OrderSummaryResponse>builder()
                .content(responses)
                .page(orderPage.getNumber())
                .size(orderPage.getSize())
                .totalPages(orderPage.getTotalPages())
                .totalElements(
                        orderPage.getTotalElements())
                .build();
    }
}