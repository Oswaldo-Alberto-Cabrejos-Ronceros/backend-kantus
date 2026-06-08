package com.kantus.kantusbackend.whatsapp.service;

/**
 * Resultado de un intento de envío a la API de Meta.
 * Nunca representa una excepción: el envío de WhatsApp no debe tumbar el flujo de negocio.
 */
public record WhatsAppSendResult(boolean success, String metaMessageId, String error) {

    public static WhatsAppSendResult ok(String metaMessageId) {
        return new WhatsAppSendResult(true, metaMessageId, null);
    }

    public static WhatsAppSendResult failed(String error) {
        return new WhatsAppSendResult(false, null, error);
    }
}
