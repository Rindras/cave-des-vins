package com.cavedesvins.synchronization.service.impl;

import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.sale.dto.CancelSaleRequest;
import com.cavedesvins.sale.dto.CreateSaleRequest;
import com.cavedesvins.sale.entity.Sale;
import com.cavedesvins.sale.repository.SaleRepository;
import com.cavedesvins.sale.service.SaleService;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SyncServiceImpl implements SyncService {

    private static final Logger log = LoggerFactory.getLogger(SyncServiceImpl.class);

    private final SyncOperationRepository syncOperationRepository;
    private final DeviceRepository deviceRepository;
    private final ObjectMapper objectMapper;
    private final SaleService saleService;
    private final SaleRepository saleRepository;

    @Override
    @Transactional
    public PushSyncResponse push(PushSyncRequest request) {
        List<SyncOperationResult> results = new ArrayList<>();

        for (SyncOperationDto opDto : request.operations()) {
            Optional<SyncOperation> existing = syncOperationRepository.findByOperationUuid(opDto.operationUuid());
            if (existing.isPresent()) {
                results.add(new SyncOperationResult(opDto.operationUuid(), SyncStatus.SUCCESS, existing.get().getServerEntityId(), null));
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
                Long serverEntityId = dispatch(opDto);
                op.setServerEntityId(serverEntityId);
                op.setStatus(SyncStatus.SUCCESS);
                op.setProcessedAt(LocalDateTime.now());
                syncOperationRepository.save(op);
                results.add(new SyncOperationResult(opDto.operationUuid(), SyncStatus.SUCCESS, serverEntityId, null));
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

    private Long dispatch(SyncOperationDto opDto) {
        return switch (opDto.operationType()) {
            case SALE_CREATE -> {
                CreateSaleRequest req = objectMapper.convertValue(opDto.payload(), CreateSaleRequest.class);
                yield saleService.create(req).id();
            }
            case SALE_CANCEL -> {
                CancelSaleRequest req = objectMapper.convertValue(opDto.payload(), CancelSaleRequest.class);
                Sale sale = saleRepository.findByOperationUuid(opDto.entityId())
                        .orElseThrow(() -> new BusinessException("SALE_NOT_FOUND",
                                "Sale not found: " + opDto.entityId(), HttpStatus.NOT_FOUND));
                saleService.cancel(sale.getId(), req);
                yield sale.getId();
            }
            default -> throw new BusinessException("UNSUPPORTED_OPERATION",
                    "Unsupported operation type: " + opDto.operationType(), HttpStatus.BAD_REQUEST);
        };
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
