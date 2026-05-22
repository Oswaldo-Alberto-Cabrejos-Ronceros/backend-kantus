package com.kantus.kantusbackend.comprobante.dto;

import com.kantus.kantusbackend.comprobante.enums.ComprobanteType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos del comprobante enviados desde el frontend al momento de cobrar.
 * Se embebe dentro de SaleRequest (campo opcional).
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ComprobanteRequest {

    @NotNull
    private ComprobanteType tipo;

    @NotBlank
    private String clienteNombre;

    /** DNI para BOLETA, RUC para FACTURA */
    @NotBlank
    private String clienteDocumento;
}
