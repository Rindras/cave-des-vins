package com.cavedesvins.sale.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateSaleItemRequest(
        @NotNull Long productId,
        @NotNull @DecimalMin("0.001") BigDecimal quantity,
        @DecimalMin("0.00") BigDecimal discountAmount
) {}
