package com.example.chat.domain.enums;

/**
 * Enum representing the status of a connection request.
 * Connection must be APPROVED before chat room is created.
 */
public enum ConnectionStatus {
    PENDING,
    APPROVED,
    REJECTED
}
