package com.cavedesvins.cash.dto;

import com.cavedesvins.cash.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FinancialTransactionResponse(
        Long id,
        Long cashRegisterId,
        TransactionType transactionType,
        BigDecimal amount,
        LocalDateTime transactionDate,
        String referenceType,
        Long referenceId,
        String description,
        Long userId
) {}
