package com.kantus.kantusbackend.comprobante.dto;

import com.kantus.kantusbackend.comprobante.enums.ComprobanteType;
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
public class ComprobanteResponse {
    private Integer id;
    private ComprobanteType tipo;
    /** Serie + correlativo formateado: B001-00000123 */
    private String numeroComprobante;
    private String serie;
    private Integer correlativo;
    private String clienteNombre;
    private String clienteDocumento;
    private String orderCode;
    private String saleCode;
    private BigDecimal total;
    /** Monto recibido y vuelto (solo pago en efectivo; null en otros métodos). */
    private BigDecimal montoRecibido;
    private BigDecimal vuelto;
    private String itemsJson;
    private String metodoPago;
    private String cobradoPor;
    private LocalDateTime fechaEmision;
    /** URL relativa a la vista HTML imprimible */
    private String viewUrl;
}
