package com.example.chat.dto.socket;

import com.example.chat.domain.enums.MessageStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for message status updates.
 * Used for delivery and read receipts.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageStatusDto {
    
    private String messageId;
    private String chatId;
    private MessageStatus status;
}
