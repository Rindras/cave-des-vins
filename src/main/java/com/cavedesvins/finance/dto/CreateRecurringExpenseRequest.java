package com.cavedesvins.finance.dto;

import com.cavedesvins.finance.enums.RecurrenceFrequency;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateRecurringExpenseRequest(
        @NotNull Long categoryId,
        @NotNull String description,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull RecurrenceFrequency frequency,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        String attachmentUrl
) {}
