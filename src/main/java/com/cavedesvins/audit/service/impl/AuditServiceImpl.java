package com.cavedesvins.audit.service.impl;

import com.cavedesvins.audit.dto.AuditLogResponse;
import com.cavedesvins.audit.entity.AuditLog;
import com.cavedesvins.audit.enums.AuditAction;
import com.cavedesvins.audit.repository.AuditLogRepository;
import com.cavedesvins.audit.service.AuditService;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public PageResponse<AuditLogResponse> findAll(int page, int size) {
        return PageResponse.from(
                auditLogRepository.findAll(new PageParams(page, size, "serverTimestamp", "desc").toPageable())
                        .map(this::toResponse)
        );
    }

    @Override
    public AuditLogResponse findById(Long id) {
        return auditLogRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("AuditLog", id));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(AuditAction action, String entityType, Long entityId, String description, Long userId) {
        AuditLog log = AuditLog.builder()
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .userId(userId)
                .build();
        auditLogRepository.save(log);
    }

    private AuditLogResponse toResponse(AuditLog l) {
        return new AuditLogResponse(l.getId(), l.getOperationUuid(), l.getUserId(),
                l.getDeviceId(), l.getAction(), l.getEntityType(), l.getEntityId(),
                l.getDescription(), l.getClientTimestamp(), l.getServerTimestamp(), l.getIpAddress());
    }
}
