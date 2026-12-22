package com.cavedesvins.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(max = 255) String email,
        Long employeeId
) {}
