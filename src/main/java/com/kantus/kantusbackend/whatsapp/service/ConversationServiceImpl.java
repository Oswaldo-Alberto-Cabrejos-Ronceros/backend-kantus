package com.kantus.kantusbackend.whatsapp.service;

import com.kantus.kantusbackend.comprobante.repository.ComprobanteRepository;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.enums.OrderType;
import com.kantus.kantusbackend.whatsapp.config.WhatsAppProperties;
import com.kantus.kantusbackend.whatsapp.dto.ConversationResponse;
import com.kantus.kantusbackend.whatsapp.dto.MessageResponse;
import com.kantus.kantusbackend.whatsapp.entity.WhatsAppConversation;
import com.kantus.kantusbackend.whatsapp.entity.WhatsAppMessage;
import com.kantus.kantusbackend.whatsapp.enums.ConversationMode;
import com.kantus.kantusbackend.whatsapp.enums.MessageDirection;
import com.kantus.kantusbackend.whatsapp.enums.MessageStatus;
import com.kantus.kantusbackend.whatsapp.mapper.WhatsAppMapper;
import com.kantus.kantusbackend.whatsapp.repository.WhatsAppConversationRepository;
import com.kantus.kantusbackend.whatsapp.repository.WhatsAppMessageRepository;
import com.kantus.kantusbackend.whatsapp.websocket.ChatNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ConversationServiceImpl implements IConversationService {

    private static final Logger log = LoggerFactory.getLogger(ConversationServiceImpl.class);
    private static final int PREVIEW_MAX = 200;

    private final WhatsAppConversationRepository conversationRepository;
    private final WhatsAppMessageRepository messageRepository;
    private final WhatsAppMapper mapper;
    private final IWhatsAppSender sender;
    private final IBotHandler botHandler;
    private final ChatNotifier notifier;
    private final WhatsAppProperties properties;
    private final ComprobanteRepository comprobanteRepository;

    public ConversationServiceImpl(WhatsAppConversationRepository conversationRepository,
                                   WhatsAppMessageRepository messageRepository,
                                   WhatsAppMapper mapper,
                                   IWhatsAppSender sender,
                                   IBotHandler botHandler,
                                   ChatNotifier notifier,
                                   WhatsAppProperties properties,
                                   ComprobanteRepository comprobanteRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.mapper = mapper;
        this.sender = sender;
        this.botHandler = botHandler;
        this.notifier = notifier;
        this.properties = properties;
        this.comprobanteRepository = comprobanteRepository;
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  Entrante (desde el webhook)
    // ──────────────────────────────────────────────────────────────────────────

    @Override
    @Async
    @Transactional
    public void processInbound(String phoneNumber, String customerName, String messageText, String metaMessageId) {
        // Idempotencia: Meta reenvía el mismo webhook varias veces.
        if (metaMessageId != null && messageRepository.existsByMetaMessageId(metaMessageId)) {
            log.debug("Mensaje entrante duplicado ignorado (metaMessageId={})", metaMessageId);
            return;
        }

        String phone = normalizePhone(phoneNumber);
        WhatsAppConversation conversation = findOrCreateActiveConversation(phone, customerName);

        if (isBlank(conversation.getCustomerName()) && !isBlank(customerName)) {
            conversation.setCustomerName(customerName);
        }

        WhatsAppMessage inbound = recordMessage(
                conversation, MessageDirection.INBOUND, messageText, null, metaMessageId, MessageStatus.READ, true);

        notifier.notifyNewMessage(conversation.getId(), mapper.toMessageResponse(inbound));
        notifier.notifyConversationUpdated(mapper.toResponse(conversation));

        if (conversation.getMode() == ConversationMode.BOT) {
            applyBotDecision(conversation, botHandler.handle(conversation, messageText));
        }
        // En MANUAL/CLOSED solo se registra el mensaje; el dashboard ya fue notificado.
    }

    private void applyBotDecision(WhatsAppConversation conversation, BotResponse decision) {
        if (decision.newMode() != null) {
            conversation.setMode(decision.newMode());
            conversationRepository.save(conversation);
        }
        if (decision.reply() != null) {
            sendAndRecordOutbound(conversation, decision.reply(), null);
        }
        if (decision.raiseAlert()) {
            notifier.notifyAlert(mapper.toResponse(conversation));
        }
    }

    @Override
    @Transactional
    public void updateMessageStatus(String metaMessageId, String status) {
        MessageStatus parsed = parseStatus(status);
        if (parsed == null) {
            return;
        }
        messageRepository.findByMetaMessageId(metaMessageId).ifPresent(message -> {
            message.setStatus(parsed);
            messageRepository.save(message);
            notifier.notifyNewMessage(message.getConversation().getId(), mapper.toMessageResponse(message));
        });
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  Saliente
    // ──────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public MessageResponse sendOutbound(Long conversationId, String content, Long userId) {
        WhatsAppConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversación no encontrada con id: " + conversationId));

        // Cuando un humano responde, la conversación pasa a manejo manual.
        if (conversation.getMode() != ConversationMode.MANUAL) {
            conversation.setMode(ConversationMode.MANUAL);
        }

        WhatsAppMessage message = sendAndRecordOutbound(conversation, content, userId);
        return mapper.toMessageResponse(message);
    }

    @Override
    @Async
    @Transactional
    public void sendAutomaticStatusUpdate(Order order, OrderStatus newStatus) {
        // Nunca propaga excepciones: un fallo de WhatsApp no debe afectar el pedido.
        try {
            if (isBlank(order.getCustomerPhone())) {
                return;
            }
            String text = buildStatusMessage(order, newStatus);
            if (text == null) {
                return; // estado sin notificación al cliente
            }

            String phone = normalizePhone(order.getCustomerPhone());
            WhatsAppConversation conversation = conversationRepository
                    .findFirstByOrderIdOrderByLastMessageAtDesc(order.getId())
                    .orElseGet(() -> findOrCreateActiveConversation(phone, order.getCustomerName()));

            if (conversation.getOrderId() == null) {
                conversation.setOrderId(order.getId());
            }
            if (isBlank(conversation.getCustomerName()) && !isBlank(order.getCustomerName())) {
                conversation.setCustomerName(order.getCustomerName());
            }

            sendAndRecordOutbound(conversation, text, null);

            // Al entregar el pedido, mandar también el link de la boleta si existe
            if (newStatus == OrderStatus.ENTREGADO) {
                sendComprobanteLink(conversation, order.getCode());
            }

        } catch (Exception ex) {
            log.error("No se pudo enviar la actualización automática de WhatsApp para el pedido {}: {}",
                    order.getId(), ex.getMessage());
        }
    }

    /** Busca el comprobante del pedido y envía el link de visualización por WhatsApp. */
    private void sendComprobanteLink(WhatsAppConversation conversation, String orderCode) {
        try {
            comprobanteRepository.findByOrderCode(orderCode).ifPresent(comp -> {
                String url = properties.getBaseUrl()
                        + "/api/comprobantes/" + comp.getId() + "/view";
                String msg = "🧾 Tu comprobante de pago está disponible aquí:\n" + url;
                sendAndRecordOutbound(conversation, msg, null);
                log.info("Boleta enviada por WhatsApp para pedido {}", orderCode);
            });
        } catch (Exception ex) {
            log.warn("No se pudo enviar la boleta por WhatsApp para pedido {}: {}", orderCode, ex.getMessage());
        }
    }

    private WhatsAppMessage sendAndRecordOutbound(WhatsAppConversation conversation, String content, Long userId) {
        WhatsAppSendResult result = sender.sendText(conversation.getPhoneNumber(), content);
        MessageStatus status = result.success() ? MessageStatus.SENT : MessageStatus.FAILED;

        WhatsAppMessage message = recordMessage(
                conversation, MessageDirection.OUTBOUND, content, userId, result.metaMessageId(), status, false);

        notifier.notifyNewMessage(conversation.getId(), mapper.toMessageResponse(message));
        notifier.notifyConversationUpdated(mapper.toResponse(conversation));
        return message;
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  Consultas / dashboard
    // ──────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<ConversationResponse> getConversations(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return conversationRepository.findAllByOrderByLastMessageAtDesc(pageable)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MessageResponse> getMessages(Long conversationId, int page, int size) {
        if (!conversationRepository.existsById(conversationId)) {
            throw new ResourceNotFoundException("Conversación no encontrada con id: " + conversationId);
        }
        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findByConversation_IdOrderBySentAtAsc(conversationId, pageable)
                .map(mapper::toMessageResponse);
    }

    @Override
    @Transactional
    public ConversationResponse changeMode(Long conversationId, ConversationMode mode) {
        WhatsAppConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversación no encontrada con id: " + conversationId));
        conversation.setMode(mode);
        conversationRepository.save(conversation);
        ConversationResponse response = mapper.toResponse(conversation);
        notifier.notifyConversationUpdated(response);
        return response;
    }

    @Override
    @Transactional
    public ConversationResponse markAsRead(Long conversationId) {
        WhatsAppConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversación no encontrada con id: " + conversationId));
        conversation.setUnreadCount(0);
        conversationRepository.save(conversation);
        ConversationResponse response = mapper.toResponse(conversation);
        notifier.notifyConversationUpdated(response);
        return response;
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  Helpers
    // ──────────────────────────────────────────────────────────────────────────

    private WhatsAppConversation findOrCreateActiveConversation(String phoneNumber, String customerName) {
        return conversationRepository
                .findFirstByPhoneNumberAndModeNotOrderByLastMessageAtDesc(phoneNumber, ConversationMode.CLOSED)
                .orElseGet(() -> {
                    WhatsAppConversation conversation = new WhatsAppConversation();
                    conversation.setPhoneNumber(phoneNumber);
                    conversation.setCustomerName(customerName);
                    conversation.setMode(ConversationMode.BOT);
                    conversation.setUnreadCount(0);
                    conversation.setLastMessageAt(LocalDateTime.now());
                    return conversationRepository.save(conversation);
                });
    }

    private WhatsAppMessage recordMessage(WhatsAppConversation conversation, MessageDirection direction,
                                          String content, Long userId, String metaMessageId,
                                          MessageStatus status, boolean incrementUnread) {
        WhatsAppMessage message = new WhatsAppMessage();
        message.setConversation(conversation);
        message.setDirection(direction);
        message.setContent(content);
        message.setSentByUserId(userId);
        message.setMetaMessageId(metaMessageId);
        message.setStatus(status);
        message.setSentAt(LocalDateTime.now());
        WhatsAppMessage saved = messageRepository.save(message);

        conversation.setLastMessageAt(saved.getSentAt());
        conversation.setLastMessagePreview(preview(content));
        if (incrementUnread) {
            conversation.setUnreadCount(conversation.getUnreadCount() + 1);
        }
        conversationRepository.save(conversation);
        return saved;
    }

    private String buildStatusMessage(Order order, OrderStatus status) {
        boolean isDelivery = order.getType() == OrderType.DELIVERY;
        String code = order.getCode();
        return switch (status) {
            case PREPARANDO -> "👨‍🍳 Tu pedido " + code + " está en preparación.";
            case LISTO -> isDelivery
                    ? "📦 Tu pedido " + code + " está listo y saldrá en camino en breve."
                    : "🍽️ Tu pedido " + code + " ya está listo.";
            case CAMINO -> "🛵 Tu pedido *#" + code + "* va en camino. "
                    + "Nuestro repartidor se comunicará contigo para coordinar la entrega. 📞";
            case ENTREGADO -> "✅ Tu pedido " + code + " fue entregado. ¡Buen provecho! 😋";
            case CANCELADO -> "❌ Tu pedido " + code + " fue cancelado. Si tenés dudas, escribinos por aquí.";
            case PENDIENTE -> {
                // Solo para delivery: mensaje de bienvenida + confirmación de dirección
                if (!isDelivery || isBlank(order.getLocation())) yield null;
                yield "¡Hola " + order.getCustomerName() + "! 👋 Recibimos tu pedido *#" + code + "*.\n\n"
                        + "📍 Dirección registrada: *" + order.getLocation() + "*\n\n"
                        + "¿Es correcta? Responde *SÍ* para confirmar o *NO* si hay un error.\n\n"
                        + "⏱️ Tiempo estimado de entrega: aproximadamente "
                        + properties.getDeliveryEstimateMinutes() + " minutos.";
            }
        };
    }

    private MessageStatus parseStatus(String status) {
        if (status == null) {
            return null;
        }
        return switch (status.toLowerCase()) {
            case "sent" -> MessageStatus.SENT;
            case "delivered" -> MessageStatus.DELIVERED;
            case "read" -> MessageStatus.READ;
            case "failed" -> MessageStatus.FAILED;
            default -> null;
        };
    }

    /**
     * Normaliza el número al formato E.164 sin el '+'.
     * Si el número ya incluye código de país (empieza con 51 para Perú y tiene 11 dígitos)
     * lo deja como está. Si solo tiene 9 dígitos (número local peruano) agrega el 51.
     */
    private String normalizePhone(String phone) {
        if (phone == null) return null;
        String digits = phone.replaceAll("[^0-9]", "");
        // Número local peruano: 9 dígitos → agregar código de país 51
        if (digits.length() == 9) {
            digits = "51" + digits;
        }
        return digits;
    }

    private String preview(String content) {
        if (content == null) {
            return null;
        }
        return content.length() <= PREVIEW_MAX ? content : content.substring(0, PREVIEW_MAX);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
