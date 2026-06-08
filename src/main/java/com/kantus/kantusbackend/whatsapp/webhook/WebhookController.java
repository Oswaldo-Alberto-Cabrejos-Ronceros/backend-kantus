package com.kantus.kantusbackend.whatsapp.webhook;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kantus.kantusbackend.whatsapp.config.WhatsAppProperties;
import com.kantus.kantusbackend.whatsapp.service.IConversationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Webhook de Meta (WhatsApp Cloud API).
 *  - GET  /api/whatsapp/webhook  → verificación inicial (hub.challenge)
 *  - POST /api/whatsapp/webhook  → recepción de mensajes y delivery receipts
 *
 * El POST responde 200 de inmediato (Meta exige &lt; 5s) y el procesamiento real
 * ocurre de forma asíncrona dentro de ConversationService.
 */
@RestController
@RequestMapping("/api/whatsapp/webhook")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final WhatsAppProperties properties;
    private final WhatsAppSignatureVerifier signatureVerifier;
    private final WhatsAppWebhookParser parser;
    private final IConversationService conversationService;
    private final ObjectMapper objectMapper;

    public WebhookController(WhatsAppProperties properties,
                            WhatsAppSignatureVerifier signatureVerifier,
                            WhatsAppWebhookParser parser,
                            IConversationService conversationService,
                            ObjectMapper objectMapper) {
        this.properties = properties;
        this.signatureVerifier = signatureVerifier;
        this.parser = parser;
        this.conversationService = conversationService;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public ResponseEntity<String> verify(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String verifyToken,
            @RequestParam(name = "hub.challenge", required = false) String challenge) {

        if ("subscribe".equals(mode) && properties.getVerifyToken() != null
                && properties.getVerifyToken().equals(verifyToken)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @PostMapping
    public ResponseEntity<Void> receive(
            @RequestBody(required = false) String payload,
            @RequestHeader(name = "X-Hub-Signature-256", required = false) String signature) {

        if (!signatureVerifier.isValid(payload, signature)) {
            log.warn("Webhook de WhatsApp con firma inválida — rechazado.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            JsonNode root = objectMapper.readTree(payload);

            parser.extractMessages(root).forEach(msg ->
                    conversationService.processInbound(
                            msg.phoneNumber(), msg.customerName(), msg.text(), msg.metaMessageId()));

            parser.extractStatuses(root).forEach(status ->
                    conversationService.updateMessageStatus(status.metaMessageId(), status.status()));
        } catch (Exception ex) {
            // Nunca devolvemos error a Meta por un payload raro: evitamos reintentos en bucle.
            log.error("Error procesando webhook de WhatsApp: {}", ex.getMessage());
        }

        return ResponseEntity.ok().build();
    }
}
