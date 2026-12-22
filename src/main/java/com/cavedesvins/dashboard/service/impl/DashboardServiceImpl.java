package com.cavedesvins.dashboard.service.impl;

import com.cavedesvins.dashboard.dto.DashboardOverviewResponse;
import com.cavedesvins.dashboard.dto.FinancialIndicatorsResponse;
import com.cavedesvins.dashboard.dto.SalesIndicatorsResponse;
import com.cavedesvins.dashboard.service.DashboardService;
import com.cavedesvins.finance.repository.ExpenseRepository;
import com.cavedesvins.product.repository.ProductRepository;
import com.cavedesvins.sale.repository.SaleRepository;
import com.cavedesvins.stock.repository.StockBalanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final StockBalanceRepository stockBalanceRepository;
    private final ExpenseRepository expenseRepository;

    @Override
    public DashboardOverviewResponse getOverview() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime now = LocalDateTime.now();

        BigDecimal todaySales = saleRepository.sumTotalBetween(todayStart, now);
        BigDecimal monthSales = saleRepository.sumTotalBetween(monthStart, now);
        long totalProducts = productRepository.count();
        long lowStockCount = stockBalanceRepository.findLowStockBalances().size();

        return new DashboardOverviewResponse(todaySales, monthSales, totalProducts,
                lowStockCount, 0L, BigDecimal.ZERO, BigDecimal.ZERO, 0L);
    }

    @Override
    public SalesIndicatorsResponse getSalesIndicators() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime weekStart = LocalDate.now().minusDays(6).atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        BigDecimal daily = saleRepository.sumTotalBetween(todayStart, now);
        BigDecimal weekly = saleRepository.sumTotalBetween(weekStart, now);
        BigDecimal monthly = saleRepository.sumTotalBetween(monthStart, now);
        BigDecimal total = saleRepository.sumTotalBetween(LocalDateTime.of(2000, 1, 1, 0, 0), now);
        long count = saleRepository.count();
        BigDecimal avg = count > 0 ? total.divide(BigDecimal.valueOf(count), 2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;

        return new SalesIndicatorsResponse(daily, weekly, monthly, total, avg, count);
    }

    @Override
    public FinancialIndicatorsResponse getFinancialIndicators() {
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());

        BigDecimal revenue = saleRepository.sumTotalBetween(monthStart.atStartOfDay(), monthEnd.atTime(23, 59, 59));
        BigDecimal expenses = expenseRepository.sumPaidBetween(monthStart, monthEnd);
        BigDecimal grossMargin = revenue.subtract(BigDecimal.ZERO); // COGS would be computed separately
        BigDecimal operatingResult = grossMargin.subtract(expenses);

        return new FinancialIndicatorsResponse(revenue, BigDecimal.ZERO, grossMargin,
                expenses, BigDecimal.ZERO, expenses, operatingResult,
                BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
