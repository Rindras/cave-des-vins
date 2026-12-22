package com.cavedesvins.cash.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OpenCashSessionRequest(
        @NotNull Long cashRegisterId,
        @NotNull @DecimalMin("0.00") BigDecimal openingBalance
) {}
