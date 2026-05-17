package com.kantus.kantusbackend.sale.dto;

import com.kantus.kantusbackend.sale.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SaleRequest {
    @NotNull
    private Integer orderId;

    @NotNull
    private PaymentMethod metodo;
}
