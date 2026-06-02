package com.example.user_api.dto;

public record UserResponse(
        Long id,
        String name,
        String email
) {}
