package com.cavedesvins.dashboard.dto;

import java.math.BigDecimal;

public record SalesIndicatorsResponse(
        BigDecimal dailySales,
        BigDecimal weeklySales,
        BigDecimal monthlySales,
        BigDecimal totalSales,
        BigDecimal averageTransactionValue,
        long totalTransactions
) {}
