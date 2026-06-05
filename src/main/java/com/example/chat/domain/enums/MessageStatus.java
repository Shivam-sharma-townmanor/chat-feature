package com.example.chat.domain.enums;

/**
 * Enum representing the delivery status of a message.
 * Tracks message lifecycle from sent to delivered to read.
 */
public enum MessageStatus {
    SENT,
    DELIVERED,
    READ
}
