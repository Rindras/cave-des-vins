package com.cavedesvins.purchase.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.purchase.dto.CreatePurchaseOrderRequest;
import com.cavedesvins.purchase.dto.PurchaseOrderResponse;
import com.cavedesvins.purchase.dto.ReceiveMerchandiseRequest;
import com.cavedesvins.purchase.service.PurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/purchases")
@Tag(name = "Purchase Orders", description = "Purchase order management")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @GetMapping
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    @Operation(summary = "List purchase orders")
    public ResponseEntity<ApiResponse<PageResponse<PurchaseOrderResponse>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(purchaseService.findAll(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(purchaseService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PRODUCT_CREATE')")
    @Operation(summary = "Create purchase order")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> create(@Valid @RequestBody CreatePurchaseOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(purchaseService.create(request)));
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('PRODUCT_CREATE')")
    @Operation(summary = "Confirm purchase order")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(purchaseService.confirm(id)));
    }

    @PostMapping("/{id}/receive")
    @PreAuthorize("hasAuthority('STOCK_ADJUST')")
    @Operation(summary = "Receive merchandise")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> receive(@PathVariable Long id,
                                                                      @Valid @RequestBody ReceiveMerchandiseRequest request) {
        return ResponseEntity.ok(ApiResponse.success(purchaseService.receiveMerchandise(id, request)));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "Cancel purchase order")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(purchaseService.cancel(id)));
    }
}
