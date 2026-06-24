package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {

    private String productName;

    private Integer quantity;

    private BigDecimal price;
}