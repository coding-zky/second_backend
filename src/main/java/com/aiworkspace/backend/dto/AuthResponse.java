package com.aiworkspace.backend.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        UserDto user
) {
    public record UserDto(Long id, String email) {}

    public static AuthResponse of(String accessToken, String refreshToken, Long userId, String email) {
        return new AuthResponse(accessToken, refreshToken, new UserDto(userId, email));
    }

    public static AuthResponse tokensOnly(String accessToken, String refreshToken) {
        return new AuthResponse(accessToken, refreshToken, null);
    }
}
