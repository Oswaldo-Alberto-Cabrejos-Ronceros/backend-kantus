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
    private String clienteNombre;
    private String clienteDocumento;
    private String orderCode;
    private String saleCode;
    private BigDecimal total;
    private String itemsJson;
    private String metodoPago;
    private String cobradoPor;
    private LocalDateTime fechaEmision;
    /** URL relativa a la vista HTML imprimible */
    private String viewUrl;
}
