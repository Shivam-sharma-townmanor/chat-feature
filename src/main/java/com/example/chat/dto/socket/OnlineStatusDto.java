package com.example.chat.dto.socket;

import com.example.chat.domain.enums.SenderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for online/offline status updates.
 * Broadcasts user presence to relevant chat rooms.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnlineStatusDto {
    
    private String userId;
    private SenderType userType;
    private Boolean isOnline;
}
