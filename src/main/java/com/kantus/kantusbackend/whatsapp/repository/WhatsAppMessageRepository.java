package com.kantus.kantusbackend.whatsapp.repository;

import com.kantus.kantusbackend.whatsapp.entity.WhatsAppMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WhatsAppMessageRepository extends JpaRepository<WhatsAppMessage, Long> {

    Page<WhatsAppMessage> findByConversation_IdOrderBySentAtAsc(Long conversationId, Pageable pageable);

    /** Idempotencia: descarta webhooks entrantes repetidos. */
    boolean existsByMetaMessageId(String metaMessageId);

    /** Para aplicar delivery receipts a un mensaje saliente. */
    Optional<WhatsAppMessage> findByMetaMessageId(String metaMessageId);
}
