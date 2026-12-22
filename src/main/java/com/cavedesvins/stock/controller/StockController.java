package com.cavedesvins.stock.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.stock.dto.CreateStockAdjustmentRequest;
import com.cavedesvins.stock.dto.StockBalanceResponse;
import com.cavedesvins.stock.dto.StockMovementResponse;
import com.cavedesvins.stock.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stock")
@Tag(name = "Stock", description = "Stock balances and movements")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping("/{productId}")
    @PreAuthorize("hasAuthority('STOCK_READ')")
    @Operation(summary = "Get product stock balance")
    public ResponseEntity<ApiResponse<StockBalanceResponse>> getBalance(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(stockService.getBalance(productId)));
    }

    @GetMapping("/alerts")
    @PreAuthorize("hasAuthority('STOCK_READ')")
    @Operation(summary = "Get low stock alerts")
    public ResponseEntity<ApiResponse<List<StockBalanceResponse>>> getLowStockAlerts() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getLowStockAlerts()));
    }

    @GetMapping("/movements")
    @PreAuthorize("hasAuthority('STOCK_READ')")
    @Operation(summary = "Get all stock movements")
    public ResponseEntity<ApiResponse<PageResponse<StockMovementResponse>>> getMovements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(stockService.getMovements(page, size)));
    }

    @GetMapping("/movements/{productId}")
    @PreAuthorize("hasAuthority('STOCK_READ')")
    public ResponseEntity<ApiResponse<PageResponse<StockMovementResponse>>> getMovementsByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(stockService.getMovementsByProduct(productId, page, size)));
    }

    @PostMapping("/adjustments")
    @PreAuthorize("hasAuthority('STOCK_ADJUST')")
    @Operation(summary = "Create manual stock adjustment")
    public ResponseEntity<ApiResponse<StockMovementResponse>> createAdjustment(
            @Valid @RequestBody CreateStockAdjustmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(stockService.createAdjustment(request)));
    }
}
