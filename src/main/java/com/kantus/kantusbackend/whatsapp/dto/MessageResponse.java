package com.kantus.kantusbackend.whatsapp.dto;

import com.kantus.kantusbackend.whatsapp.enums.MessageDirection;
import com.kantus.kantusbackend.whatsapp.enums.MessageStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class MessageResponse {
    private Long id;
    private Long conversationId;
    private MessageDirection direction;
    private String content;
    private Long sentByUserId;
    private MessageStatus status;
    private LocalDateTime sentAt;
}
