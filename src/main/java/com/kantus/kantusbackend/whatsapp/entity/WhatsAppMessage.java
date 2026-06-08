package com.kantus.kantusbackend.whatsapp.entity;

import com.kantus.kantusbackend.security.auditory.entity.Auditable;
import com.kantus.kantusbackend.whatsapp.enums.MessageDirection;
import com.kantus.kantusbackend.whatsapp.enums.MessageStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "whatsapp_messages",
        indexes = {
                @Index(name = "idx_wa_msg_conversation", columnList = "conversation_id"),
                @Index(name = "idx_wa_msg_meta_id", columnList = "meta_message_id")
        }
)
public class WhatsAppMessage extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private WhatsAppConversation conversation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MessageDirection direction;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /** Null si lo envió el bot o el sistema (no un empleado). */
    @Column(name = "sent_by_user_id")
    private Long sentByUserId;

    /** ID que devuelve Meta. Sirve para idempotencia (inbound) y delivery receipts (outbound). */
    @Column(name = "meta_message_id")
    private String metaMessageId;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private MessageStatus status;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;
}
