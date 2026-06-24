package com.ecommerce.service;

import com.ecommerce.dto.request.CheckoutRequest;
import com.ecommerce.dto.response.OrderSummaryResponse;
import com.ecommerce.dto.response.PaginatedResponse;

public interface CheckoutService {

    OrderSummaryResponse checkout(
            CheckoutRequest request);

    OrderSummaryResponse getOrderSummary(
            Long orderId);
    
    PaginatedResponse<OrderSummaryResponse>
    getOrderHistory(
            Long userId,
            int page,
            int size);
    
}