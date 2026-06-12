package com.kantus.kantusbackend.comprobante.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Configuración del comprobante (emisor, IGV y series) leída de application.properties
 * bajo el prefijo {@code comprobante.*}. Externaliza los datos legales de la empresa
 * para no hardcodearlos en la plantilla.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "comprobante")
public class ComprobanteProperties {

    /** Tasa de IGV (Perú = 0.18). El precio al público ya incluye IGV. */
    private BigDecimal igv = new BigDecimal("0.18");

    private final Emisor emisor = new Emisor();
    private final Serie serie = new Serie();

    @Getter
    @Setter
    public static class Emisor {
        private String razonSocial = "KANTUS S.A.C.";
        private String ruc = "00000000000";
        private String direccion = "";
    }

    @Getter
    @Setter
    public static class Serie {
        private String boleta = "B001";
        private String factura = "F001";
    }
}
