package com.kantus.kantusbackend.whatsapp.webhook;

/** Delivery receipt (sent/delivered/read/failed) extraído del payload de Meta. */
public record DeliveryStatus(String metaMessageId, String status) {
}
