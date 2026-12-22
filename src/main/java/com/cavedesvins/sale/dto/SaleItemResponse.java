package com.cavedesvins.sale.dto;

import java.math.BigDecimal;

public record SaleItemResponse(
        Long id,
        Long productId,
        String productNameSnapshot,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal purchaseCostSnapshot,
        BigDecimal discountAmount,
        BigDecimal totalAmount
) {}
