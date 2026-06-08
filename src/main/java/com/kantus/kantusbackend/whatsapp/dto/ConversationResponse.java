package com.kantus.kantusbackend.whatsapp.dto;

import com.kantus.kantusbackend.whatsapp.enums.ConversationMode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ConversationResponse {
    private Long id;
    private String phoneNumber;
    private String customerName;
    private Integer orderId;
    private ConversationMode mode;
    private int unreadCount;
    private LocalDateTime lastMessageAt;
    private String lastMessagePreview;
}
