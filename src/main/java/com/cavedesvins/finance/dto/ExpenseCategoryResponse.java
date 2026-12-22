package com.cavedesvins.finance.dto;

import com.cavedesvins.finance.enums.ExpenseType;

public record ExpenseCategoryResponse(
        Long id,
        String name,
        String description,
        ExpenseType expenseType,
        boolean active
) {}
