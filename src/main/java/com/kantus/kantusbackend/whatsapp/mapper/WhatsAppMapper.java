package com.kantus.kantusbackend.whatsapp.mapper;

import com.kantus.kantusbackend.whatsapp.dto.ConversationResponse;
import com.kantus.kantusbackend.whatsapp.dto.MessageResponse;
import com.kantus.kantusbackend.whatsapp.entity.WhatsAppConversation;
import com.kantus.kantusbackend.whatsapp.entity.WhatsAppMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WhatsAppMapper {

    ConversationResponse toResponse(WhatsAppConversation conversation);

    List<ConversationResponse> toResponseList(List<WhatsAppConversation> conversations);

    @Mapping(target = "conversationId", source = "conversation.id")
    MessageResponse toMessageResponse(WhatsAppMessage message);
}
