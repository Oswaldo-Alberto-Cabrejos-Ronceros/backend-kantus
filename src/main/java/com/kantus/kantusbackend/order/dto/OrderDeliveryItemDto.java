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
public class OrderDeliveryItemDto {
    private Integer id;
    private String name;
    private BigDecimal priceUnitary;
    private Integer quantity;
}
