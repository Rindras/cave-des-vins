package com.cavedesvins.purchase.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ReceiveItemRequest(
        @NotNull Long itemId,
        @NotNull @DecimalMin("0.000") BigDecimal receivedQuantity
) {}
