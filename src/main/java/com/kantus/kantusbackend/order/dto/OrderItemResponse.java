package com.kantus.kantusbackend.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemResponse {
    private Integer id;
    private Integer productId;
    private String productName;
    private BigDecimal priceUnitary;
    private Integer quantity;
    private BigDecimal subtotal;
    private String productImageUrl;
}
