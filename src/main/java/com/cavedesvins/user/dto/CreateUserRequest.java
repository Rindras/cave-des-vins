package com.cavedesvins.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreateUserRequest(
        @NotBlank @Size(min = 3, max = 100) String username,
        @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        Long employeeId,
        Set<String> roleNames
) {}
