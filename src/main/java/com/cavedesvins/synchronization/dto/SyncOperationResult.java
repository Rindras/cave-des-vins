package com.cavedesvins.synchronization.dto;

import com.cavedesvins.synchronization.enums.SyncStatus;

public record SyncOperationResult(
        String operationUuid,
        SyncStatus status,
        Long serverEntityId,
        String errorMessage
) {}
