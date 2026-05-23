package com.kantus.kantusbackend.cashbox.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    @DecimalMin(value = "10.00", message = "El monto de apertura debe ser al menos S/ 10")
    private BigDecimal openingAmount;

    private Long employeeId;
}
