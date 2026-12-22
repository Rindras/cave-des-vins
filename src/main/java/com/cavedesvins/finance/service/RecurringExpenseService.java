package com.cavedesvins.finance.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.finance.dto.CreateRecurringExpenseRequest;
import com.cavedesvins.finance.dto.RecurringExpenseResponse;

public interface RecurringExpenseService {
    PageResponse<RecurringExpenseResponse> findAll(int page, int size);
    RecurringExpenseResponse findById(Long id);
    RecurringExpenseResponse create(CreateRecurringExpenseRequest request);
    RecurringExpenseResponse toggleStatus(Long id);
    void generateDueExpenses();
}
