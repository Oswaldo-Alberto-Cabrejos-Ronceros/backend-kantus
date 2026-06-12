package com.kantus.kantusbackend.sale.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kantus.kantusbackend.comprobante.dto.ComprobanteRequest;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SaleRequest {
    /** Pedido único a cobrar. Opcional si se envía {@code orderIds}. */
    private Integer orderId;

    /**
     * Cuenta de mesa: varias comandas que se cobran juntas en una sola venta,
     * un solo movimiento de caja y una sola boleta. Si está presente tiene
     * prioridad sobre {@code orderId}.
     */
    private List<Integer> orderIds;

    @NotNull
    @JsonProperty("metodo")
    private PaymentMethod paymentMethod;

    /** Opcional: si es null el backend busca la caja abierta activa. */
    private Integer cashBoxId;

    // Solo se usa cuando metodo == EFECTIVO; representa cuánto entregó el cliente
    private BigDecimal amountReceived;

    /** Datos opcionales del cliente para la boleta (siempre se genera una). */
    private ComprobanteRequest comprobante;
}
