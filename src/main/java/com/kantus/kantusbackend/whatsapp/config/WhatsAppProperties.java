package com.kantus.kantusbackend.whatsapp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuración de la integración con WhatsApp Cloud API (Meta).
 * Valores en application.properties bajo el prefijo "app.whatsapp".
 */
@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "app.whatsapp")
public class WhatsAppProperties {

    /** Token de acceso permanente de la app de Meta. */
    private String token;

    /** ID del número de teléfono (phone_number_id) emisor. */
    private String phoneId;

    /** Token que definís vos para la verificación del webhook (GET de Meta). */
    private String verifyToken;

    /** App Secret de Meta. Si está vacío, se omite la verificación de firma (solo para testing). */
    private String appSecret;

    /** Base de la Graph API. */
    private String apiUrl = "https://graph.facebook.com/v19.0";

    /** Tiempo estimado de entrega que comunica el bot. */
    private int deliveryEstimateMinutes = 45;

    /** URL pública del backend (ngrok en dev, dominio real en prod).
     *  Se inyecta desde app.base-url para construir links de comprobantes. */
    @org.springframework.beans.factory.annotation.Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    /** True si hay credenciales mínimas para poder enviar mensajes. */
    public boolean isConfigured() {
        return token != null && !token.isBlank()
                && phoneId != null && !phoneId.isBlank();
    }
}
