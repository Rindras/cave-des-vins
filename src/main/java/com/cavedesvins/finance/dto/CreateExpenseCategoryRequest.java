package com.cavedesvins.finance.dto;

import com.cavedesvins.finance.enums.ExpenseType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateExpenseCategoryRequest(
        @NotBlank String name,
        String description,
        @NotNull ExpenseType expenseType
) {}
