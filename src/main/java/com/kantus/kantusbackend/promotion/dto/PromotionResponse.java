package com.kantus.kantusbackend.promotion.dto;

import com.kantus.kantusbackend.promotion.enums.DiscountType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PromotionResponse {
    private Long id;
    private Integer productId;
    private DiscountType tipo;
    private BigDecimal valor;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Boolean status;
}
