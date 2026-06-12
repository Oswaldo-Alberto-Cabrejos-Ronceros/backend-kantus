package com.kantus.kantusbackend.promotion.dto;

import com.kantus.kantusbackend.promotion.enums.DiscountType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PromotionRequest {

    @NotNull(message = "El producto es obligatorio")
    private Integer productId;

    @NotNull(message = "El tipo de oferta es obligatorio")
    private DiscountType tipo;

    @NotNull(message = "El valor es obligatorio")
    @Positive(message = "El valor debe ser mayor a cero")
    private BigDecimal valor;
}
