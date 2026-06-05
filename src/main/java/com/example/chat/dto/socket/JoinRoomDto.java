package com.example.chat.dto.socket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for joining a chat room via Socket.IO.
 * Contains authentication and room identification.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JoinRoomDto {
    
    private String chatId;
    private String userId;
    private String token;
}
