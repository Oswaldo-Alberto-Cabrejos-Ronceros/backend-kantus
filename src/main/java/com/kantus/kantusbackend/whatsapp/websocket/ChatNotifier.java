package com.kantus.kantusbackend.whatsapp.websocket;

import com.kantus.kantusbackend.whatsapp.dto.ConversationResponse;
import com.kantus.kantusbackend.whatsapp.dto.MessageResponse;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Publica eventos al dashboard por WebSocket/STOMP (servidor → cliente).
 *
 * Canales:
 *  - /topic/chat.list           lista de conversaciones actualizada
 *  - /topic/chat.{conversationId} mensajes de una conversación
 *  - /topic/chat.alert          el bot escaló a MANUAL (atención requerida)
 */
@Component
public class ChatNotifier {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatNotifier(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyNewMessage(Long conversationId, MessageResponse message) {
        messagingTemplate.convertAndSend("/topic/chat." + conversationId, message);
    }

    public void notifyConversationUpdated(ConversationResponse conversation) {
        messagingTemplate.convertAndSend("/topic/chat.list", conversation);
    }

    public void notifyAlert(ConversationResponse conversation) {
        messagingTemplate.convertAndSend("/topic/chat.alert", conversation);
    }
}
