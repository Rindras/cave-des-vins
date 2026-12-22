package com.cavedesvins.audit.service;

import com.cavedesvins.audit.dto.AuditLogResponse;
import com.cavedesvins.audit.enums.AuditAction;
import com.cavedesvins.common.response.PageResponse;

public interface AuditService {
    PageResponse<AuditLogResponse> findAll(int page, int size);
    AuditLogResponse findById(Long id);
    void log(AuditAction action, String entityType, Long entityId, String description, Long userId);
}
