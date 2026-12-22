package com.cavedesvins.finance.dto;

import com.cavedesvins.finance.enums.RecurrenceFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecurringExpenseResponse(
        Long id,
        Long categoryId,
        String description,
        BigDecimal amount,
        RecurrenceFrequency frequency,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate nextDueDate,
        boolean active,
        String attachmentUrl
) {}
