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

    @Column(name = "dia", nullable = false)
    private LocalDate date;

    @Column(name = "hora", nullable = false)
    private LocalTime time;

    @Column(name = "codigo_pedidos")
    private String orderCodes;

    @Column(name = "tipo_comprobante")
    private String receiptType;

    /** Payment method of the associated sale (EFECTIVO, YAPE, TARJETA, MERCADO_PAGO). Null for manual movements. */
    @Column(name = "metodo_pago")
    private String paymentMethod;

    @Column(name = "descripcion", nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private MovementType type;

    @Column(name = "monto", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
}
