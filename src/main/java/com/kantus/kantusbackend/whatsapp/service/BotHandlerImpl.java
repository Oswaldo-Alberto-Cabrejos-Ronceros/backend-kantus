package com.kantus.kantusbackend.whatsapp.service;

import com.kantus.kantusbackend.whatsapp.config.WhatsAppProperties;
import com.kantus.kantusbackend.whatsapp.entity.WhatsAppConversation;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Set;

@Component
public class BotHandlerImpl implements IBotHandler {

    private static final Set<String> CONFIRM_WORDS = Set.of("si", "sí", "ok", "okay", "correcto", "confirmo", "dale");
    private static final Set<String> REJECT_WORDS = Set.of("no", "incorrecto", "error", "mal", "equivocado");
    private static final Set<String> HUMAN_WORDS = Set.of("hablar", "agente", "ayuda", "humano", "persona", "reclamo");

    private final WhatsAppProperties properties;

    public BotHandlerImpl(WhatsAppProperties properties) {
        this.properties = properties;
    }

    @Override
    public BotResponse handle(WhatsAppConversation conversation, String messageText) {
        String normalized = normalize(messageText);

        if (containsAny(normalized, CONFIRM_WORDS)) {
            return BotResponse.reply(
                    "¡Gracias por confirmar! 🎉 Tu pedido está en preparación. "
                            + "Tiempo estimado: " + properties.getDeliveryEstimateMinutes() + " minutos.");
        }

        if (containsAny(normalized, REJECT_WORDS) || containsAny(normalized, HUMAN_WORDS)) {
            return BotResponse.escalate(
                    "Entiendo, un agente te contactará en breve para ayudarte. 🙋");
        }

        // Cualquier otro texto: respuesta genérica, sigue en modo BOT.
        return BotResponse.reply(
                "Tu pedido está en proceso, te avisaremos de cualquier novedad. "
                        + "Si necesitás hablar con un agente, escribí \"ayuda\".");
    }

    /** Minúsculas, sin tildes y recortado, para comparar de forma robusta. */
    private String normalize(String text) {
        if (text == null) {
            return "";
        }
        String lower = text.trim().toLowerCase();
        String stripped = Normalizer.normalize(lower, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return stripped;
    }

    private boolean containsAny(String normalizedText, Set<String> keywords) {
        for (String word : normalizedText.split("\\W+")) {
            if (keywords.contains(word)) {
                return true;
            }
        }
        return false;
    }
}
