package com.cavedesvins.stock.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockBalanceResponse(
        Long productId,
        BigDecimal quantity,
        LocalDateTime updatedAt
) {}
