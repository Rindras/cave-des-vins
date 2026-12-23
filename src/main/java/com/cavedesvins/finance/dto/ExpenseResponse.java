package com.cavedesvins.finance.dto;

import com.cavedesvins.finance.enums.ExpenseStatus;
import com.cavedesvins.payment.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExpenseResponse(
        Long id,
        String expenseNumber,
        Long categoryId,
        String description,
        BigDecimal amount,
        BigDecimal paidAmount,
        BigDecimal remainingAmount,
        LocalDate expenseDate,
        LocalDate dueDate,
        ExpenseStatus status,
        PaymentMethod paymentMethod,
        LocalDateTime paymentDate,
        String notes,
        String attachmentUrl,
        LocalDateTime createdAt
) {}
