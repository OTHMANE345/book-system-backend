package com.book.dto.auth;

public record AuthResponse(
        String token,
        String email,
        String fullName,
        String role
) {}