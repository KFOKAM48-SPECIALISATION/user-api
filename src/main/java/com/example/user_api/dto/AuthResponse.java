package com.example.user_api.dto;

public record AuthResponse(
        String token,
        String tokenType,
        Long userId,
        String name,
        String email
) {
    public AuthResponse(String token, Long userId, String name, String email) {
        this(token, "Bearer", userId, name, email);
    }
}
