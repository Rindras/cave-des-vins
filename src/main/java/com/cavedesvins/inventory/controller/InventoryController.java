package com.cavedesvins.inventory.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.inventory.dto.CreateInventorySessionRequest;
import com.cavedesvins.inventory.dto.InventorySessionResponse;
import com.cavedesvins.inventory.dto.RecordCountedQuantitiesRequest;
import com.cavedesvins.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventories")
@Tag(name = "Inventory", description = "Inventory session management")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    @PreAuthorize("hasAuthority('INVENTORY_MANAGE')")
    @Operation(summary = "List inventory sessions")
    public ResponseEntity<ApiResponse<PageResponse<InventorySessionResponse>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.findAll(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('INVENTORY_MANAGE')")
    public ResponseEntity<ApiResponse<InventorySessionResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('INVENTORY_MANAGE')")
    @Operation(summary = "Create inventory session")
    public ResponseEntity<ApiResponse<InventorySessionResponse>> create(@RequestBody CreateInventorySessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(inventoryService.create(request)));
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasAuthority('INVENTORY_MANAGE')")
    public ResponseEntity<ApiResponse<InventorySessionResponse>> start(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.start(id)));
    }

    @PostMapping("/{id}/items")
    @PreAuthorize("hasAuthority('INVENTORY_MANAGE')")
    @Operation(summary = "Record counted quantities")
    public ResponseEntity<ApiResponse<InventorySessionResponse>> recordCounts(@PathVariable Long id,
                                                                              @Valid @RequestBody RecordCountedQuantitiesRequest request) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.recordCounts(id, request)));
    }

    @PostMapping("/{id}/validate")
    @PreAuthorize("hasAuthority('INVENTORY_MANAGE')")
    @Operation(summary = "Validate inventory and apply adjustments")
    public ResponseEntity<ApiResponse<InventorySessionResponse>> validate(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.validate(id)));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('INVENTORY_MANAGE')")
    public ResponseEntity<ApiResponse<InventorySessionResponse>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.cancel(id)));
    }
}
