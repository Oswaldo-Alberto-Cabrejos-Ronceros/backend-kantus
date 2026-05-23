package com.kantus.kantusbackend.sale.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class SaleSummaryDto {
    private Integer id;

    @JsonProperty("cliente")
    private String customerName;

    @JsonProperty("fecha")
    private LocalDateTime date;

    private BigDecimal total;

    @JsonProperty("estado")
    private String status;

    @JsonProperty("metodoPago")
    private String paymentMethod;

    private Integer orderId;
}
