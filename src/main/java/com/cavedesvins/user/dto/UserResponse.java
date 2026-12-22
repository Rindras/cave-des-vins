package com.cavedesvins.user.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record UserResponse(
        Long id,
        String username,
        String email,
        Long employeeId,
        boolean active,
        LocalDateTime lastLoginAt,
        Set<String> roles,
        LocalDateTime createdAt
) {}
