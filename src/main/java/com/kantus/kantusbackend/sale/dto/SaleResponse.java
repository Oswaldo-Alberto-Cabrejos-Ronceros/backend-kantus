package com.kantus.kantusbackend.sale.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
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
public class SaleResponse {
    private Integer id;

    @JsonProperty("codigo")
    private String code;

    @JsonProperty("fecha")
    private LocalDateTime date;

    @JsonProperty("metodo")
    private PaymentMethod paymentMethod;

    @JsonProperty("monto")
    private BigDecimal amount;

    private Integer orderId;
    private String orderCode;

    /** ID del comprobante generado (null si no se solicitó) */
    private Integer comprobanteId;
}
