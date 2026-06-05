package com.example.chat.dto.request;

import com.example.chat.domain.enums.MessageType;
import com.example.chat.domain.enums.SenderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for sending a new message in a chat room.
 * Supports different message types including text, images, and special requests.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequestDto {
    
    @NotBlank(message = "Chat ID is required")
    private String chatId;
    
    @NotBlank(message = "Sender ID is required")
    private String senderId;
    
    @NotNull(message = "Sender type is required")
    private SenderType senderType;
    
    @NotNull(message = "Message type is required")
    private MessageType messageType;
    
    private String content;
    
    private String imageUrl;
}
