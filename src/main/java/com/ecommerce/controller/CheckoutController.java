package com.ecommerce.controller;

import com.ecommerce.dto.request.CheckoutRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.OrderSummaryResponse;
import com.ecommerce.dto.response.PaginatedResponse;
import com.ecommerce.service.CheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderSummaryResponse>>
    checkout(
            @Valid
            @RequestBody
            CheckoutRequest request) {

        return ResponseEntity.status(
                        HttpStatus.CREATED)
                .body(
                        ApiResponse
                                .<OrderSummaryResponse>builder()
                                .success(true)
                                .message(
                                        "Checkout completed")
                                .data(
                                        checkoutService.checkout(
                                                request))
                                .build()
                );
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderSummaryResponse>>
    getOrderSummary(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                ApiResponse
                        .<OrderSummaryResponse>builder()
                        .success(true)
                        .message(
                                "Order summary")
                        .data(
                                checkoutService
                                        .getOrderSummary(
                                                orderId))
                        .build()
        );
    }
    
    
    @GetMapping("/history/{userId}")
    public ResponseEntity<
            ApiResponse<
                    PaginatedResponse<
                            OrderSummaryResponse>>>
    history(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0")
            int page,
            @RequestParam(defaultValue = "5")
            int size) {

        return ResponseEntity.ok(
                ApiResponse
                        .<PaginatedResponse<
                                OrderSummaryResponse>>
                                builder()
                        .success(true)
                        .message("Order History")
                        .data(
                                checkoutService
                                        .getOrderHistory(
                                                userId,
                                                page,
                                                size))
                        .build());
    }
}