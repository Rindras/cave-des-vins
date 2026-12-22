package com.cavedesvins.audit.controller;

import com.cavedesvins.audit.dto.AuditLogResponse;
import com.cavedesvins.audit.service.AuditService;
import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.common.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/audit-logs")
@Tag(name = "Audit", description = "Business audit log")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    @PreAuthorize("hasAuthority('AUDIT_READ')")
    @Operation(summary = "Search audit logs")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponse>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(auditService.findAll(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('AUDIT_READ')")
    public ResponseEntity<ApiResponse<AuditLogResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(auditService.findById(id)));
    }
}
