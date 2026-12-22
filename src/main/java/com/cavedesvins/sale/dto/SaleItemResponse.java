package com.cavedesvins.sale.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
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
