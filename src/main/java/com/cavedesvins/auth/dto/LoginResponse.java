package com.cavedesvins.auth.dto;

import java.util.Set;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        Long userId,
        String username,
        Set<String> permissions
) {
    public LoginResponse(String accessToken, String refreshToken, long expiresIn,
                         Long userId, String username, Set<String> permissions) {
        this(accessToken, refreshToken, "Bearer", expiresIn, userId, username, permissions);
    }
}
