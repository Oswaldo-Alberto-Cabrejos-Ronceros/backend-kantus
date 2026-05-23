package com.kantus.kantusbackend.cashbox.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kantus.kantusbackend.cashbox.enums.MovementType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MovementCashboxResponse {
    private Integer id;
    private Integer cashBoxId;

    @JsonProperty("dia")
    private LocalDate date;

    @JsonProperty("hora")
    private LocalTime time;

    @JsonProperty("codigoPedidos")
    private String orderCodes;

    @JsonProperty("tipoComprobante")
    private String receiptType;

    @JsonProperty("metodoPago")
    private String paymentMethod;

    @JsonProperty("descripcion")
    private String description;

    @JsonProperty("tipo")
    private MovementType type;

    @JsonProperty("monto")
    private BigDecimal amount;
}
