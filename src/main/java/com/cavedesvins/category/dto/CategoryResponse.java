package com.cavedesvins.category.dto;

import java.time.LocalDateTime;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        Long parentCategoryId,
        boolean active,
        LocalDateTime createdAt
) {}
