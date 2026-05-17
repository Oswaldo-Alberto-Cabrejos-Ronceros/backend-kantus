package com.kantus.kantusbackend.product.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductTopDto {
    private Integer id;
    private String productName;
    private Long quantity;
    private BigDecimal totalCollected;
}
