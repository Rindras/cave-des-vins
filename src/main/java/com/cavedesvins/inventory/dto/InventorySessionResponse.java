package com.cavedesvins.inventory.dto;

import com.cavedesvins.inventory.enums.InventoryStatus;

import java.time.LocalDateTime;
import java.util.List;

public record InventorySessionResponse(
        Long id,
        String inventoryNumber,
        InventoryStatus status,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        Long createdBy,
        Long validatedBy,
        String notes,
        LocalDateTime createdAt,
        List<InventoryItemResponse> items
) {}
