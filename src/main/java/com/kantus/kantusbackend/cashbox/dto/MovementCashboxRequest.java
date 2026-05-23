package com.kantus.kantusbackend.cashbox.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty("codigoPedidos")
    private String orderCodes;

    @JsonProperty("tipoComprobante")
    private String receiptType;

    @NotBlank
    @JsonProperty("descripcion")
    private String description;

    @NotNull
    @JsonProperty("tipo")
    private MovementType type;

    @NotNull
    @Positive
    @JsonProperty("monto")
    private BigDecimal amount;
}
