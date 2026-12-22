package com.cavedesvins.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductPriceHistoryResponse(
        Long id,
        Long productId,
        BigDecimal previousPurchasePrice,
        BigDecimal newPurchasePrice,
        BigDecimal previousSellingPrice,
        BigDecimal newSellingPrice,
        Long changedBy,
        LocalDateTime changedAt,
        String reason
) {}
