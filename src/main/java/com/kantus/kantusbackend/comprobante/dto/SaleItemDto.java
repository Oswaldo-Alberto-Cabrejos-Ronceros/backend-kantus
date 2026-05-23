package com.kantus.kantusbackend.comprobante.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class SaleItemDto {
    private final String name;
    private final int quantity;
    private final BigDecimal unitPrice;
}
