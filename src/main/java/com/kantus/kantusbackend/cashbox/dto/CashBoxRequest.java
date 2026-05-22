package com.kantus.kantusbackend.cashbox.dto;

import jakarta.validation.constraints.NotBlank;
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
public class CashBoxRequest {
    @NotBlank
    private String name;

    @NotNull
    @Positive(message = "El monto de apertura debe ser mayor a cero")
    private BigDecimal openingAmount;

    private Long employeeId;
}
