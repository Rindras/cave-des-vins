package com.cavedesvins.sale.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.payment.dto.PaymentResponse;
import com.cavedesvins.payment.service.PaymentService;
import com.cavedesvins.sale.dto.CancelSaleRequest;
import com.cavedesvins.sale.dto.CreateSaleRequest;
import com.cavedesvins.sale.dto.SaleResponse;
import com.cavedesvins.sale.service.SaleService;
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
@RequestMapping("/api/v1/sales")
@Tag(name = "Sales", description = "Sales management")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;
    private final PaymentService paymentService;

    @GetMapping
    @PreAuthorize("hasAuthority('SALE_CREATE')")
    @Operation(summary = "Search sales")
    public ResponseEntity<ApiResponse<PageResponse<SaleResponse>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(saleService.findAll(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SALE_CREATE')")
    public ResponseEntity<ApiResponse<SaleResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(saleService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SALE_CREATE')")
    @Operation(summary = "Create sale")
    public ResponseEntity<ApiResponse<SaleResponse>> create(@Valid @RequestBody CreateSaleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(saleService.create(request)));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('SALE_CANCEL')")
    @Operation(summary = "Cancel sale")
    public ResponseEntity<ApiResponse<SaleResponse>> cancel(@PathVariable Long id,
                                                            @Valid @RequestBody CancelSaleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(saleService.cancel(id, request)));
    }

    @GetMapping("/{id}/payments")
    @PreAuthorize("hasAuthority('SALE_CREATE')")
    @Operation(summary = "Get sale payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPayments(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.findBySaleId(id)));
    }
}
