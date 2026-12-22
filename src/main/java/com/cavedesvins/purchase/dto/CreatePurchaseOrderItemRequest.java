package com.cavedesvins.purchase.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreatePurchaseOrderItemRequest(
        @NotNull Long productId,
        @NotNull @DecimalMin("0.001") BigDecimal orderedQuantity,
        @NotNull @DecimalMin("0.00") BigDecimal unitPurchasePrice
) {}
