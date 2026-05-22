package com.kantus.kantusbackend.cashbox.dto;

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
    private LocalDate dia;
    private LocalTime hora;
    private String codigoPedidos;
    private String tipoComprobante;
    private String metodoPago;
    private String descripcion;
    private MovementType tipo;
    private BigDecimal monto;
}
