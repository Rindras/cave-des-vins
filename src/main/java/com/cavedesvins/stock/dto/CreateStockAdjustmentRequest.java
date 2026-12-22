package com.cavedesvins.stock.dto;

import com.cavedesvins.stock.enums.MovementType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateStockAdjustmentRequest(
        @NotNull Long productId,
        @NotNull BigDecimal quantity,
        @NotNull MovementType movementType,
        String reason
) {}
