package com.kantus.kantusbackend.whatsapp.service;

public interface IWhatsAppSender {

    /**
     * Envía un mensaje de texto libre a través de la WhatsApp Cloud API.
     * Solo válido dentro de la ventana de 24h o con números de prueba.
     * No lanza excepciones: ante un fallo devuelve un resultado con success=false.
     */
    WhatsAppSendResult sendText(String phoneNumber, String content);
}
