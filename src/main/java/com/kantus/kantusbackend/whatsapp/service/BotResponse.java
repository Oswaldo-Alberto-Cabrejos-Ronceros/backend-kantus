package com.kantus.kantusbackend.whatsapp.service;

import com.kantus.kantusbackend.whatsapp.enums.ConversationMode;

/**
 * Decisión del bot ante un mensaje entrante.
 *
 * @param reply      texto a responder (null = no responder nada)
 * @param newMode    nuevo modo de la conversación (null = mantener el actual)
 * @param raiseAlert true si hay que avisar al dashboard que se requiere atención humana
 */
public record BotResponse(String reply, ConversationMode newMode, boolean raiseAlert) {

    public static BotResponse reply(String reply) {
        return new BotResponse(reply, null, false);
    }

    public static BotResponse escalate(String reply) {
        return new BotResponse(reply, ConversationMode.MANUAL, true);
    }
}
