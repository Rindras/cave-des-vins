package com.cavedesvins.synchronization.dto;

import com.cavedesvins.synchronization.enums.OperationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record SyncOperationDto(
        @NotBlank String operationUuid,
        @NotNull OperationType operationType,
        String entityType,
        String entityId,
        LocalDateTime clientTimestamp,
        Object payload
) {}
