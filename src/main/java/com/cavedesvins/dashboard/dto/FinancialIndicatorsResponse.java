package com.cavedesvins.dashboard.dto;

import java.math.BigDecimal;

public record FinancialIndicatorsResponse(
        BigDecimal revenue,
        BigDecimal costOfGoodsSold,
        BigDecimal grossMargin,
        BigDecimal operatingExpenses,
        BigDecimal employeeSalaries,
        BigDecimal totalExpenses,
        BigDecimal estimatedOperatingResult,
        BigDecimal cashBalance,
        BigDecimal pendingExpenses
) {}
