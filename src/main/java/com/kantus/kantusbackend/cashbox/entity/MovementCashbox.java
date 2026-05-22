package com.kantus.kantusbackend.cashbox.entity;

import com.kantus.kantusbackend.cashbox.enums.MovementType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "movements_cashbox")
public class MovementCashbox {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashbox_id", nullable = false)
    private CashBox cashBox;

    @Column(nullable = false)
    private LocalDate dia;

    @Column(nullable = false)
    private LocalTime hora;

    @Column(name = "codigo_pedidos")
    private String codigoPedidos;

    @Column(name = "tipo_comprobante")
    private String tipoComprobante;

    /** Método de pago de la venta asociada (EFECTIVO, YAPE, TARJETA, MERCADO_PAGO). Null en movimientos manuales. */
    @Column(name = "metodo_pago")
    private String metodoPago;

    @Column(nullable = false)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovementType tipo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;
}
