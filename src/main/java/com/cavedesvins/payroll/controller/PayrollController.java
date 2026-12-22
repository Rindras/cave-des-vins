package com.cavedesvins.payroll.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.payroll.dto.*;
import com.cavedesvins.payroll.service.PayrollService;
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
@RequestMapping("/api/v1/payroll")
@Tag(name = "Payroll", description = "Salary and payroll management")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;

    @GetMapping
    @PreAuthorize("hasAuthority('PAYROLL_MANAGE')")
    @Operation(summary = "List salary payments")
    public ResponseEntity<ApiResponse<PageResponse<SalaryPaymentResponse>>> findAll(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(payrollService.findAll(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PAYROLL_MANAGE')")
    public ResponseEntity<ApiResponse<SalaryPaymentResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(payrollService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PAYROLL_MANAGE')")
    @Operation(summary = "Create salary payment")
    public ResponseEntity<ApiResponse<SalaryPaymentResponse>> create(@Valid @RequestBody CreateSalaryPaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(payrollService.createPayment(request)));
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasAuthority('PAYROLL_MANAGE')")
    @Operation(summary = "Confirm salary payment")
    public ResponseEntity<ApiResponse<SalaryPaymentResponse>> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(payrollService.confirmPayment(id)));
    }

    @PostMapping("/salary-records")
    @PreAuthorize("hasAuthority('PAYROLL_MANAGE')")
    @Operation(summary = "Create salary record")
    public ResponseEntity<ApiResponse<SalaryRecordResponse>> createRecord(@Valid @RequestBody CreateSalaryRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(payrollService.createSalaryRecord(request)));
    }

    @GetMapping("/salary-records/{employeeId}")
    @PreAuthorize("hasAuthority('PAYROLL_MANAGE')")
    @Operation(summary = "Get salary history for employee")
    public ResponseEntity<ApiResponse<List<SalaryRecordResponse>>> getSalaryHistory(@PathVariable Long employeeId) {
        return ResponseEntity.ok(ApiResponse.success(payrollService.getSalaryHistory(employeeId)));
    }
}
