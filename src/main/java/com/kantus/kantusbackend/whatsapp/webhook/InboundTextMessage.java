package com.kantus.kantusbackend.whatsapp.webhook;

/** Mensaje de texto entrante ya extraído del payload de Meta. */
public record InboundTextMessage(String phoneNumber, String customerName, String text, String metaMessageId) {
}
