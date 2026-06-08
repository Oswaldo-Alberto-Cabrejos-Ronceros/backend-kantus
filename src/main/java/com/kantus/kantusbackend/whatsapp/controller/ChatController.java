package com.kantus.kantusbackend.whatsapp.controller;

import com.kantus.kantusbackend.security.session.entity.CustomUserDetails;
import com.kantus.kantusbackend.whatsapp.dto.ConversationResponse;
import com.kantus.kantusbackend.whatsapp.dto.MessageResponse;
import com.kantus.kantusbackend.whatsapp.dto.SendMessageRequest;
import com.kantus.kantusbackend.whatsapp.enums.ConversationMode;
import com.kantus.kantusbackend.whatsapp.service.IConversationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final IConversationService conversationService;

    public ChatController(IConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @GetMapping("/conversations")
    public Page<ConversationResponse> getConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return conversationService.getConversations(page, size);
    }

    @GetMapping("/conversations/{id}/messages")
    public Page<MessageResponse> getMessages(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        return conversationService.getMessages(id, page, size);
    }

    @PostMapping("/conversations/{id}/send")
    public MessageResponse send(
            @PathVariable Long id,
            @Valid @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails != null ? userDetails.getId() : null;
        return conversationService.sendOutbound(id, request.getContent(), userId);
    }

    @PatchMapping("/conversations/{id}/mode")
    public ConversationResponse changeMode(
            @PathVariable Long id,
            @RequestParam ConversationMode mode) {
        return conversationService.changeMode(id, mode);
    }

    @PatchMapping("/conversations/{id}/read")
    public ConversationResponse markAsRead(@PathVariable Long id) {
        return conversationService.markAsRead(id);
    }
}
