package com.cavedesvins.dashboard.dto;

import java.math.BigDecimal;

public record DashboardOverviewResponse(
        BigDecimal todaySales,
        BigDecimal monthSales,
        long totalProducts,
        long lowStockCount,
        long outOfStockCount,
        BigDecimal cashBalance,
        BigDecimal pendingExpenses,
        long pendingPayrolls
) {}
