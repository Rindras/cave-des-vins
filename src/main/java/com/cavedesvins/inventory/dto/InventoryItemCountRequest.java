package com.cavedesvins.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record InventoryItemCountRequest(
        @NotNull Long productId,
        @NotNull @DecimalMin("0.000") BigDecimal countedQuantity,
        String notes
) {}
