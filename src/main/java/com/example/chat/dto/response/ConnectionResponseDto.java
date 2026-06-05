package com.example.chat.dto.response;

import com.example.chat.domain.enums.ConnectionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for connection response.
 * Contains connection details including status and timestamps.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConnectionResponseDto {
    
    private String id;
    private String userId;
    private String propertyId;
    private String clientId;
    private ConnectionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional property details
    private PropertyResponseDto property;
}
