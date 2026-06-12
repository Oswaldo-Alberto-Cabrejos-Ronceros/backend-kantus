package com.kantus.kantusbackend.whatsapp.webhook;

import com.kantus.kantusbackend.whatsapp.config.WhatsAppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Verifica la firma X-Hub-Signature-256 que Meta envía en cada webhook
 * (HMAC-SHA256 del cuerpo crudo usando el App Secret).
 * Si no hay App Secret configurado, se omite la verificación (modo testing).
 */
@Component
public class WhatsAppSignatureVerifier {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppSignatureVerifier.class);
    private static final String PREFIX = "sha256=";

    private final WhatsAppProperties properties;

    public WhatsAppSignatureVerifier(WhatsAppProperties properties) {
        this.properties = properties;
    }

    public boolean isValid(String payload, String signatureHeader) {
        String appSecret = properties.getAppSecret();
        if (appSecret == null || appSecret.isBlank()) {
            return true; // sin App Secret no se valida (solo para testing)
        }
        if (signatureHeader == null || !signatureHeader.startsWith(PREFIX) || payload == null) {
            return false;
        }
        String expected = PREFIX + hmacSha256Hex(payload, appSecret);
        // Comparación en tiempo constante para evitar timing attacks.
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                signatureHeader.getBytes(StandardCharsets.UTF_8));
    }

    private String hmacSha256Hex(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (Exception ex) {
            log.error("No se pudo calcular la firma HMAC del webhook: {}", ex.getMessage());
            return "";
        }
    }
}
