package com.kantus.kantusbackend.whatsapp.service;

import com.kantus.kantusbackend.whatsapp.entity.WhatsAppConversation;

public interface IBotHandler {

    /**
     * Interpreta el texto entrante del cliente y decide qué hacer.
     * No persiste ni envía nada: solo devuelve la decisión.
     */
    BotResponse handle(WhatsAppConversation conversation, String messageText);
}
