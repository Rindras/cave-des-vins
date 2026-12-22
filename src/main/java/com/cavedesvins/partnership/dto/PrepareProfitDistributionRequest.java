package com.cavedesvins.partnership.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PrepareProfitDistributionRequest(
        @NotNull LocalDate periodStart,
        @NotNull LocalDate periodEnd,
        @NotNull BigDecimal netDistributableProfit,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal reinvestmentPercentage
) {}
