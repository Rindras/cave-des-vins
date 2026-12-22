package com.cavedesvins.synchronization.service.impl;

import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.synchronization.dto.*;
import com.cavedesvins.synchronization.entity.Device;
import com.cavedesvins.synchronization.entity.SyncOperation;
import com.cavedesvins.synchronization.enums.SyncStatus;
import com.cavedesvins.synchronization.repository.DeviceRepository;
import com.cavedesvins.synchronization.repository.SyncOperationRepository;
import com.cavedesvins.synchronization.service.SyncService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SyncServiceImpl implements SyncService {

    private static final Logger log = LoggerFactory.getLogger(SyncServiceImpl.class);

    private final SyncOperationRepository syncOperationRepository;
    private final DeviceRepository deviceRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public PushSyncResponse push(PushSyncRequest request) {
        List<SyncOperationResult> results = new ArrayList<>();

        for (SyncOperationDto opDto : request.operations()) {
            if (syncOperationRepository.existsByOperationUuid(opDto.operationUuid())) {
                results.add(new SyncOperationResult(opDto.operationUuid(), SyncStatus.SUCCESS, null, null));
                continue;
            }
            SyncOperation op = SyncOperation.builder()
                    .operationUuid(opDto.operationUuid())
                    .deviceId(request.deviceId())
                    .userId(SecurityUtils.getCurrentUserId())
                    .operationType(opDto.operationType())
                    .entityType(opDto.entityType())
                    .entityId(opDto.entityId())
                    .clientTimestamp(opDto.clientTimestamp())
                    .status(SyncStatus.RECEIVED)
                    .build();
            try {
                if (opDto.payload() != null) {
                    op.setPayload(objectMapper.writeValueAsString(opDto.payload()));
                }
                syncOperationRepository.save(op);
                // Actual operation processing would happen here
                op.setStatus(SyncStatus.SUCCESS);
                op.setProcessedAt(LocalDateTime.now());
                syncOperationRepository.save(op);
                results.add(new SyncOperationResult(opDto.operationUuid(), SyncStatus.SUCCESS, op.getServerEntityId(), null));
            } catch (Exception e) {
                log.error("Failed to process sync operation {}: {}", opDto.operationUuid(), e.getMessage());
                op.setStatus(SyncStatus.FAILED);
                op.setErrorMessage(e.getMessage());
                syncOperationRepository.save(op);
                results.add(new SyncOperationResult(opDto.operationUuid(), SyncStatus.FAILED, null, e.getMessage()));
            }
        }
        return new PushSyncResponse(results);
    }

    @Override
    @Transactional
    public void registerDevice(RegisterDeviceRequest request) {
        if (deviceRepository.existsByDeviceUuid(request.deviceUuid())) {
            return;
        }
        Device device = Device.builder()
                .deviceUuid(request.deviceUuid())
                .name(request.name())
                .userId(SecurityUtils.getCurrentUserId())
                .registeredAt(LocalDateTime.now())
                .build();
        deviceRepository.save(device);
    }

    @Override
    @Transactional
    public void revokeDevice(Long deviceId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new BusinessException("DEVICE_NOT_FOUND", "Device not found", HttpStatus.NOT_FOUND));
        device.setActive(false);
        device.setRevokedAt(LocalDateTime.now());
        deviceRepository.save(device);
    }
}
