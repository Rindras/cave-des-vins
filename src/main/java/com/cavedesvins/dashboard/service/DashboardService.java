package com.cavedesvins.dashboard.service;

import com.cavedesvins.dashboard.dto.DashboardOverviewResponse;
import com.cavedesvins.dashboard.dto.FinancialIndicatorsResponse;
import com.cavedesvins.dashboard.dto.SalesIndicatorsResponse;

public interface DashboardService {
    DashboardOverviewResponse getOverview();
    SalesIndicatorsResponse getSalesIndicators();
    FinancialIndicatorsResponse getFinancialIndicators();
}
