package com.cavedesvins.synchronization.dto;

import java.util.List;

public record PushSyncResponse(List<SyncOperationResult> results) {}
