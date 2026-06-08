package com.kantus.kantusbackend.whatsapp.repository;

import com.kantus.kantusbackend.whatsapp.entity.WhatsAppConversation;
import com.kantus.kantusbackend.whatsapp.enums.ConversationMode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WhatsAppConversationRepository extends JpaRepository<WhatsAppConversation, Long> {

    /** Conversación activa (no cerrada) más reciente para un número. */
    Optional<WhatsAppConversation> findFirstByPhoneNumberAndModeNotOrderByLastMessageAtDesc(
            String phoneNumber, ConversationMode mode);

    /** Conversación más reciente asociada a un pedido. */
    Optional<WhatsAppConversation> findFirstByOrderIdOrderByLastMessageAtDesc(Integer orderId);

    /** Listado para el dashboard, ordenado por actividad reciente. */
    Page<WhatsAppConversation> findAllByOrderByLastMessageAtDesc(Pageable pageable);
}
