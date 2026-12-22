package com.cavedesvins.partnership.dto;

import com.cavedesvins.partnership.enums.DistributionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ProfitDistributionResponse(
        Long id,
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal netDistributableProfit,
        BigDecimal reinvestmentPercentage,
        BigDecimal distributionPercentage,
        BigDecimal totalReinvestment,
        BigDecimal totalDistribution,
        DistributionStatus status,
        Long approvedBy,
        LocalDateTime approvedAt,
        List<DistributionItemResponse> items
) {}
