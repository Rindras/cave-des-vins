package com.cavedesvins.dashboard.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.dashboard.dto.DashboardOverviewResponse;
import com.cavedesvins.dashboard.dto.FinancialIndicatorsResponse;
import com.cavedesvins.dashboard.dto.SalesIndicatorsResponse;
import com.cavedesvins.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard", description = "Business indicators and reporting")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('FINANCIAL_REPORT_READ')")
    @Operation(summary = "Business overview")
    public ResponseEntity<ApiResponse<DashboardOverviewResponse>> getOverview() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getOverview()));
    }

    @GetMapping("/sales")
    @PreAuthorize("hasAuthority('SALE_CREATE')")
    @Operation(summary = "Sales indicators")
    public ResponseEntity<ApiResponse<SalesIndicatorsResponse>> getSalesIndicators() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getSalesIndicators()));
    }

    @GetMapping("/finance")
    @PreAuthorize("hasAuthority('FINANCIAL_REPORT_READ')")
    @Operation(summary = "Financial indicators")
    public ResponseEntity<ApiResponse<FinancialIndicatorsResponse>> getFinancialIndicators() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getFinancialIndicators()));
    }
}
