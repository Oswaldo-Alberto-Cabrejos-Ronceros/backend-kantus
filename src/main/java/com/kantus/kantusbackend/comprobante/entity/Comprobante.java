package com.kantus.kantusbackend.comprobante.entity;

import com.kantus.kantusbackend.comprobante.enums.ComprobanteType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Registra los datos del comprobante de pago (boleta o factura).
 * Los ítems se guardan como JSON en la columna items_json para evitar
 * una tabla adicional y facilitar la vista HTML imprimible.
 * Cuando se integre un proveedor de facturación electrónica, este
 * registro es el punto de partida.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "comprobantes")
public class Comprobante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComprobanteType tipo;

    /** Serie del comprobante (estándar SUNAT): B### boleta, F### factura. */
    @Column(length = 4)
    private String serie;

    /** Correlativo dentro de la serie. Junto a la serie forma el número: B001-00000123. */
    private Integer correlativo;

    /** Nombre o razón social del cliente */
    @Column(name = "cliente_nombre", nullable = false)
    private String clienteNombre;

    /** DNI (8 dígitos) para boleta, RUC (11 dígitos) para factura */
    @Column(name = "cliente_documento", nullable = false)
    private String clienteDocumento;

    @Column(name = "order_code", nullable = false)
    private String orderCode;

    @Column(name = "sale_code", nullable = false)
    private String saleCode;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    /** JSON con la lista de ítems: [{nombre, cantidad, precioUnit, subtotal}] */
    @Column(name = "items_json", nullable = false, columnDefinition = "TEXT")
    private String itemsJson;

    @Column(name = "metodo_pago", nullable = false)
    private String metodoPago;

    @Column(name = "cobrado_por", nullable = false)
    private String cobradoPor;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    /** Efectivo entregado por el cliente. Solo aplica cuando el pago es en EFECTIVO. */
    @Column(name = "monto_recibido", precision = 10, scale = 2)
    private BigDecimal montoRecibido;

    /** Vuelto = montoRecibido - total. Solo aplica para pago en EFECTIVO. */
    @Column(precision = 10, scale = 2)
    private BigDecimal vuelto;
}
