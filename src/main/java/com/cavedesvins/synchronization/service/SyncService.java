package com.cavedesvins.synchronization.service;

import com.cavedesvins.synchronization.dto.PushSyncRequest;
import com.cavedesvins.synchronization.dto.PushSyncResponse;
import com.cavedesvins.synchronization.dto.RegisterDeviceRequest;

public interface SyncService {
    PushSyncResponse push(PushSyncRequest request);
    void registerDevice(RegisterDeviceRequest request);
    void revokeDevice(Long deviceId);
}
