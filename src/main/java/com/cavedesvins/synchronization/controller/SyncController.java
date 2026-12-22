package com.cavedesvins.synchronization.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.synchronization.dto.PushSyncRequest;
import com.cavedesvins.synchronization.dto.PushSyncResponse;
import com.cavedesvins.synchronization.dto.RegisterDeviceRequest;
import com.cavedesvins.synchronization.service.SyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Synchronization", description = "Offline synchronization")
@RequiredArgsConstructor
public class SyncController {

    private final SyncService syncService;

    @PostMapping("/sync/push")
    @Operation(summary = "Push offline operations")
    public ResponseEntity<ApiResponse<PushSyncResponse>> push(@Valid @RequestBody PushSyncRequest request) {
        return ResponseEntity.ok(ApiResponse.success(syncService.push(request)));
    }

    @PostMapping("/devices/register")
    @Operation(summary = "Register device")
    public ResponseEntity<ApiResponse<Void>> registerDevice(@Valid @RequestBody RegisterDeviceRequest request) {
        syncService.registerDevice(request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PostMapping("/devices/{id}/revoke")
    @Operation(summary = "Revoke device")
    public ResponseEntity<ApiResponse<Void>> revokeDevice(@PathVariable Long id) {
        syncService.revokeDevice(id);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
