package com.kantus.kantusbackend.cashbox.dto;

import com.kantus.kantusbackend.cashbox.enums.MovementType;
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
public class MovementCashboxRequest {
    @NotNull
    private Integer cashBoxId;

    private String codigoPedidos;
    
    private String tipoComprobante;

    @NotBlank
    private String descripcion;

    @NotNull
    private MovementType tipo;

    @NotNull
    @Positive
    private BigDecimal monto;
}
