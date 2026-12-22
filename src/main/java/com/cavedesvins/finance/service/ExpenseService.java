package com.cavedesvins.finance.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.finance.dto.*;

import java.util.List;

public interface ExpenseService {
    PageResponse<ExpenseResponse> findAll(int page, int size);
    ExpenseResponse findById(Long id);
    ExpenseResponse create(CreateExpenseRequest request);
    ExpenseResponse update(Long id, UpdateExpenseRequest request);
    ExpenseResponse pay(Long id, PayExpenseRequest request);
    ExpenseResponse cancel(Long id);
    List<ExpenseCategoryResponse> findAllCategories();
    ExpenseCategoryResponse createCategory(CreateExpenseCategoryRequest request);
}
