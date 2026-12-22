package com.cavedesvins.cash.controller;

import com.cavedesvins.cash.dto.*;
import com.cavedesvins.cash.service.CashService;
import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.common.response.PageResponse;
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
@RequestMapping("/api/v1")
@Tag(name = "Cash Management", description = "Cash registers, sessions and transactions")
@RequiredArgsConstructor
public class CashController {

    private final CashService cashService;

    @GetMapping("/cash-registers")
    @PreAuthorize("hasAuthority('EXPENSE_READ')")
    @Operation(summary = "List cash registers")
    public ResponseEntity<ApiResponse<List<CashRegisterResponse>>> findAllRegisters() {
        return ResponseEntity.ok(ApiResponse.success(cashService.findAllRegisters()));
    }

    @PostMapping("/cash-registers")
    @PreAuthorize("hasAuthority('EXPENSE_CREATE')")
    public ResponseEntity<ApiResponse<CashRegisterResponse>> createRegister(@Valid @RequestBody CreateCashRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(cashService.createRegister(request)));
    }

    @PostMapping("/cash-sessions/open")
    @PreAuthorize("hasAuthority('SALE_CREATE')")
    @Operation(summary = "Open cash session")
    public ResponseEntity<ApiResponse<CashSessionResponse>> openSession(@Valid @RequestBody OpenCashSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(cashService.openSession(request)));
    }

    @PostMapping("/cash-sessions/{id}/close")
    @PreAuthorize("hasAuthority('SALE_CREATE')")
    @Operation(summary = "Close cash session")
    public ResponseEntity<ApiResponse<CashSessionResponse>> closeSession(@PathVariable Long id,
                                                                         @Valid @RequestBody CloseCashSessionRequest request) {
        return ResponseEntity.ok(ApiResponse.success(cashService.closeSession(id, request)));
    }

    @GetMapping("/cash-sessions")
    @PreAuthorize("hasAuthority('EXPENSE_READ')")
    public ResponseEntity<ApiResponse<PageResponse<CashSessionResponse>>> findSessions(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(cashService.findSessions(page, size)));
    }

    @GetMapping("/cash/transactions")
    @PreAuthorize("hasAuthority('FINANCIAL_REPORT_READ')")
    @Operation(summary = "List financial transactions")
    public ResponseEntity<ApiResponse<PageResponse<FinancialTransactionResponse>>> findTransactions(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(cashService.findTransactions(page, size)));
    }
}
