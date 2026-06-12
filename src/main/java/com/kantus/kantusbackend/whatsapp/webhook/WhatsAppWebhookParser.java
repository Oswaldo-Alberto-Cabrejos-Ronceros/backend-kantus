package com.kantus.kantusbackend.whatsapp.webhook;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Extrae mensajes y delivery receipts de la estructura anidada de Meta:
 * entry[].changes[].value.{messages[], statuses[], contacts[]}.
 * Tolerante a campos ausentes para no romper ante payloads parciales.
 */
@Component
public class WhatsAppWebhookParser {

    public List<InboundTextMessage> extractMessages(JsonNode root) {
        List<InboundTextMessage> result = new ArrayList<>();
        for (JsonNode value : values(root)) {
            String customerName = firstContactName(value);
            for (JsonNode message : array(value, "messages")) {
                if (!"text".equals(text(message, "type"))) {
                    continue; // por ahora solo procesamos texto
                }
                String body = message.path("text").path("body").asText(null);
                String from = text(message, "from");
                String id = text(message, "id");
                if (body != null && from != null) {
                    result.add(new InboundTextMessage(from, customerName, body, id));
                }
            }
        }
        return result;
    }

    public List<DeliveryStatus> extractStatuses(JsonNode root) {
        List<DeliveryStatus> result = new ArrayList<>();
        for (JsonNode value : values(root)) {
            for (JsonNode status : array(value, "statuses")) {
                String id = text(status, "id");
                String statusValue = text(status, "status");
                if (id != null && statusValue != null) {
                    result.add(new DeliveryStatus(id, statusValue));
                }
            }
        }
        return result;
    }

    /** Recorre entry[].changes[].value y devuelve todos los nodos "value". */
    private List<JsonNode> values(JsonNode root) {
        List<JsonNode> values = new ArrayList<>();
        if (root == null) {
            return values;
        }
        for (JsonNode entry : array(root, "entry")) {
            for (JsonNode change : array(entry, "changes")) {
                JsonNode value = change.path("value");
                if (!value.isMissingNode()) {
                    values.add(value);
                }
            }
        }
        return values;
    }

    private String firstContactName(JsonNode value) {
        JsonNode contacts = value.path("contacts");
        if (contacts.isArray() && !contacts.isEmpty()) {
            return contacts.get(0).path("profile").path("name").asText(null);
        }
        return null;
    }

    private List<JsonNode> array(JsonNode node, String field) {
        List<JsonNode> items = new ArrayList<>();
        JsonNode array = node.path(field);
        if (array.isArray()) {
            array.forEach(items::add);
        }
        return items;
    }

    private String text(JsonNode node, String field) {
        return node.path(field).asText(null);
    }
}
