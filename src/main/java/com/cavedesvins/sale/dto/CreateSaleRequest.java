package com.cavedesvins.sale.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CreateSaleRequest(
        String operationUuid,
        String deviceId,
        LocalDateTime saleDate,
        @NotEmpty @Valid List<CreateSaleItemRequest> items,
        BigDecimal discountAmount,
        String notes
) {}
