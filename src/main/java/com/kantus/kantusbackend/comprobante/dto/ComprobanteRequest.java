package com.kantus.kantusbackend.comprobante.dto;

import com.kantus.kantusbackend.comprobante.enums.ComprobanteType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos del comprobante enviados desde el frontend al momento de cobrar.
 * Se embebe dentro de SaleRequest (campo opcional).
 *
 * Todos los campos son opcionales: si están vacíos/null, el backend usa
 * valores por defecto (BOLETA / "Público General" / "00000000").
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ComprobanteRequest {

    /** Por defecto BOLETA; poner FACTURA solo si el cliente proporciona RUC. */
    private ComprobanteType tipo;

    /** Nombre del cliente — null/vacío → "Público General" */
    private String clienteNombre;

    /** DNI (BOLETA) o RUC (FACTURA) — null/vacío → "00000000" */
    private String clienteDocumento;
}
