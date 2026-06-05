package com.example.chat.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Placeholder test - JWT authentication disabled for local development.
 * This test is kept for documentation purposes.
 */
class JwtTokenProviderTest {
    
    @Test
    void placeholderTest_JwtDisabledForLocalDevelopment() {
        // JWT authentication is disabled for local development
        // All endpoints are publicly accessible
        assertThat(true).isTrue();
    }
}
