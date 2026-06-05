package com.example.chat.dto.socket;

import com.example.chat.domain.enums.SenderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for typing indicator events.
 * Notifies participants when someone is typing in the chat.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TypingEventDto {
    
    private String chatId;
    private String senderId;
    private SenderType senderType;
    private Boolean isTyping;
}
