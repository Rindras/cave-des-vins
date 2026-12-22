package com.cavedesvins.finance.controller;

import com.cavedesvins.common.response.ApiResponse;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.finance.dto.*;
import com.cavedesvins.finance.service.ExpenseService;
import com.cavedesvins.finance.service.RecurringExpenseService;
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
@Tag(name = "Finance", description = "Expense and recurring expense management")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;
    private final RecurringExpenseService recurringExpenseService;

    @GetMapping("/expenses")
    @PreAuthorize("hasAuthority('EXPENSE_READ')")
    @Operation(summary = "Search expenses")
    public ResponseEntity<ApiResponse<PageResponse<ExpenseResponse>>> findAll(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(expenseService.findAll(page, size)));
    }

    @GetMapping("/expenses/{id}")
    @PreAuthorize("hasAuthority('EXPENSE_READ')")
    public ResponseEntity<ApiResponse<ExpenseResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(expenseService.findById(id)));
    }

    @PostMapping("/expenses")
    @PreAuthorize("hasAuthority('EXPENSE_CREATE')")
    @Operation(summary = "Create expense")
    public ResponseEntity<ApiResponse<ExpenseResponse>> create(@Valid @RequestBody CreateExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(expenseService.create(request)));
    }

    @PutMapping("/expenses/{id}")
    @PreAuthorize("hasAuthority('EXPENSE_CREATE')")
    @Operation(summary = "Edit a pending expense")
    public ResponseEntity<ApiResponse<ExpenseResponse>> update(@PathVariable Long id,
                                                               @Valid @RequestBody UpdateExpenseRequest request) {
        return ResponseEntity.ok(ApiResponse.success(expenseService.update(id, request)));
    }

    @PostMapping("/expenses/{id}/pay")
    @PreAuthorize("hasAuthority('EXPENSE_CREATE')")
    @Operation(summary = "Pay expense")
    public ResponseEntity<ApiResponse<ExpenseResponse>> pay(@PathVariable Long id,
                                                            @Valid @RequestBody PayExpenseRequest request) {
        return ResponseEntity.ok(ApiResponse.success(expenseService.pay(id, request)));
    }

    @PostMapping("/expenses/{id}/cancel")
    @PreAuthorize("hasAuthority('EXPENSE_CREATE')")
    public ResponseEntity<ApiResponse<ExpenseResponse>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(expenseService.cancel(id)));
    }

    @GetMapping("/expense-categories")
    @PreAuthorize("hasAuthority('EXPENSE_READ')")
    public ResponseEntity<ApiResponse<List<ExpenseCategoryResponse>>> findAllCategories() {
        return ResponseEntity.ok(ApiResponse.success(expenseService.findAllCategories()));
    }

    @PostMapping("/expense-categories")
    @PreAuthorize("hasAuthority('EXPENSE_CREATE')")
    public ResponseEntity<ApiResponse<ExpenseCategoryResponse>> createCategory(@Valid @RequestBody CreateExpenseCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(expenseService.createCategory(request)));
    }

    @GetMapping("/recurring-expenses")
    @PreAuthorize("hasAuthority('EXPENSE_READ')")
    @Operation(summary = "List recurring expenses")
    public ResponseEntity<ApiResponse<PageResponse<RecurringExpenseResponse>>> findAllRecurring(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(recurringExpenseService.findAll(page, size)));
    }

    @PostMapping("/recurring-expenses")
    @PreAuthorize("hasAuthority('EXPENSE_CREATE')")
    public ResponseEntity<ApiResponse<RecurringExpenseResponse>> createRecurring(@Valid @RequestBody CreateRecurringExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(recurringExpenseService.create(request)));
    }

    @PutMapping("/recurring-expenses/{id}")
    @PreAuthorize("hasAuthority('EXPENSE_CREATE')")
    @Operation(summary = "Edit a recurring expense")
    public ResponseEntity<ApiResponse<RecurringExpenseResponse>> updateRecurring(@PathVariable Long id,
                                                                                 @Valid @RequestBody UpdateRecurringExpenseRequest request) {
        return ResponseEntity.ok(ApiResponse.success(recurringExpenseService.update(id, request)));
    }

    @PatchMapping("/recurring-expenses/{id}/status")
    @PreAuthorize("hasAuthority('EXPENSE_CREATE')")
    @Operation(summary = "Toggle recurring expense status")
    public ResponseEntity<ApiResponse<RecurringExpenseResponse>> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(recurringExpenseService.toggleStatus(id)));
    }
}
