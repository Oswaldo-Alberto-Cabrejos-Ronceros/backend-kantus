package com.kantus.kantusbackend.whatsapp.entity;

import com.kantus.kantusbackend.security.auditory.entity.Auditable;
import com.kantus.kantusbackend.whatsapp.enums.ConversationMode;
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
        name = "whatsapp_conversations",
        indexes = {
                @Index(name = "idx_wa_conv_phone", columnList = "phone_number"),
                @Index(name = "idx_wa_conv_order", columnList = "order_id")
        }
)
public class WhatsAppConversation extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número del cliente sin "+", tal como lo envía Meta (ej: 51987654321). */
    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(name = "customer_name")
    private String customerName;

    /** FK lógica a Order. Nullable: hay conversaciones sin pedido asociado. */
    @Column(name = "order_id")
    private Integer orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConversationMode mode = ConversationMode.BOT;

    @Column(name = "unread_count", nullable = false)
    private int unreadCount = 0;

    @Column(name = "last_message_at")
    private LocalDateTime lastMessageAt;

    @Column(name = "last_message_preview", length = 500)
    private String lastMessagePreview;
}
