package com.cavedesvins.settings.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.settings.dto.BusinessSettingResponse;
import com.cavedesvins.settings.dto.UpdateSettingRequest;
import com.cavedesvins.settings.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/settings")
@Tag(name = "Settings", description = "Business configuration")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;

    @GetMapping
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    @Operation(summary = "List all settings")
    public ResponseEntity<ApiResponse<List<BusinessSettingResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(settingsService.findAll()));
    }

    @PutMapping("/{key}")
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    @Operation(summary = "Update a setting")
    public ResponseEntity<ApiResponse<BusinessSettingResponse>> update(@PathVariable String key,
                                                                       @Valid @RequestBody UpdateSettingRequest request) {
        return ResponseEntity.ok(ApiResponse.success(settingsService.update(key, request)));
    }
}
