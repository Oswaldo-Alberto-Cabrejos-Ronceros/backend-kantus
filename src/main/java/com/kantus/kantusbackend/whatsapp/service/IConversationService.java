package com.kantus.kantusbackend.whatsapp.service;

import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.whatsapp.dto.ConversationResponse;
import com.kantus.kantusbackend.whatsapp.dto.MessageResponse;
import com.kantus.kantusbackend.whatsapp.enums.ConversationMode;
import org.springframework.data.domain.Page;

public interface IConversationService {

    /** Procesa un mensaje entrante del cliente (desde el webhook de Meta). */
    void processInbound(String phoneNumber, String customerName, String messageText, String metaMessageId);

    /** Aplica un delivery receipt (sent/delivered/read/failed) a un mensaje saliente. */
    void updateMessageStatus(String metaMessageId, String status);

    /** Un empleado responde manualmente desde el dashboard. */
    MessageResponse sendOutbound(Long conversationId, String content, Long userId);

    /** Notificación automática de cambio de estado de un pedido (llamado desde OrderService). */
    void sendAutomaticStatusUpdate(Order order, OrderStatus newStatus);

    Page<ConversationResponse> getConversations(int page, int size);

    Page<MessageResponse> getMessages(Long conversationId, int page, int size);

    ConversationResponse changeMode(Long conversationId, ConversationMode mode);

    ConversationResponse markAsRead(Long conversationId);
}
