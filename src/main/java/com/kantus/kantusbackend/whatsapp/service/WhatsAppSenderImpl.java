package com.kantus.kantusbackend.whatsapp.service;

import com.kantus.kantusbackend.whatsapp.config.WhatsAppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class WhatsAppSenderImpl implements IWhatsAppSender {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppSenderImpl.class);

    private final WhatsAppProperties properties;
    private final RestClient restClient;

    public WhatsAppSenderImpl(WhatsAppProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.create();
    }

    @Override
    public WhatsAppSendResult sendText(String phoneNumber, String content) {
        if (!properties.isConfigured()) {
            log.warn("WhatsApp no configurado (token/phoneId). Mensaje a {} NO enviado.", phoneNumber);
            return WhatsAppSendResult.failed("WhatsApp no configurado");
        }

        String url = properties.getApiUrl() + "/" + properties.getPhoneId() + "/messages";

        Map<String, Object> payload = Map.of(
                "messaging_product", "whatsapp",
                "recipient_type", "individual",
                "to", phoneNumber,
                "type", "text",
                "text", Map.of("preview_url", false, "body", content)
        );

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri(url)
                    .header("Authorization", "Bearer " + properties.getToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(Map.class);

            String metaMessageId = extractMessageId(response);
            log.info("WhatsApp enviado a {} (metaMessageId={})", phoneNumber, metaMessageId);
            return WhatsAppSendResult.ok(metaMessageId);
        } catch (Exception ex) {
            // No relanzamos: el fallo de WhatsApp no debe afectar el flujo del pedido.
            log.error("Error enviando WhatsApp a {}: {}", phoneNumber, ex.getMessage());
            return WhatsAppSendResult.failed(ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private String extractMessageId(Map<String, Object> response) {
        if (response == null) {
            return null;
        }
        Object messages = response.get("messages");
        if (messages instanceof List<?> list && !list.isEmpty()
                && list.get(0) instanceof Map<?, ?> first) {
            Object id = ((Map<String, Object>) first).get("id");
            return id != null ? id.toString() : null;
        }
        return null;
    }
}
