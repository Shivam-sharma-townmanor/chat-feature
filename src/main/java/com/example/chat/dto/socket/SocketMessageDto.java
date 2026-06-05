package com.example.chat.dto.socket;

import com.example.chat.domain.enums.MessageType;
import com.example.chat.domain.enums.SenderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Socket.IO message events.
 * Used for real-time message transmission between clients.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocketMessageDto {
    
    private String chatId;
    private String senderId;
    private SenderType senderType;
    private MessageType messageType;
    private String content;
    private String imageUrl;
}
