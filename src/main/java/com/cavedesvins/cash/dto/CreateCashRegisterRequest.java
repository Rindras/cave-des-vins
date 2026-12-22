package com.cavedesvins.cash.dto;

import com.cavedesvins.cash.enums.CashRegisterType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCashRegisterRequest(
        @NotBlank String name,
        @NotNull CashRegisterType registerType
) {}
