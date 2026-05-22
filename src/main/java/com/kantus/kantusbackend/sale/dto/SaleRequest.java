package com.kantus.kantusbackend.sale.dto;

import com.kantus.kantusbackend.comprobante.dto.ComprobanteRequest;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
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
public class SaleRequest {
    @NotNull
    private Integer orderId;

    @NotNull
    private PaymentMethod metodo;

    @NotNull
    private Integer cashBoxId;

    // Solo se usa cuando metodo == EFECTIVO; representa cuánto entregó el cliente
    private BigDecimal amountReceived;

    // Opcional: si el cliente quiere comprobante (boleta/factura)
    private ComprobanteRequest comprobante;
}
