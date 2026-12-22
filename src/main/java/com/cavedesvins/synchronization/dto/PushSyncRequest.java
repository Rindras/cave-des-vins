package com.cavedesvins.synchronization.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PushSyncRequest(
        @NotBlank String deviceId,
        @NotEmpty @Valid List<SyncOperationDto> operations
) {}
