package com.cavedesvins.audit.dto;

import com.cavedesvins.audit.enums.AuditAction;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        String operationUuid,
        Long userId,
        String deviceId,
        AuditAction action,
        String entityType,
        Long entityId,
        String description,
        LocalDateTime clientTimestamp,
        LocalDateTime serverTimestamp,
        String ipAddress
) {}
