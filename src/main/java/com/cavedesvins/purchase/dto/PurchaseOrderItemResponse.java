package com.cavedesvins.purchase.dto;

import java.math.BigDecimal;

public record PurchaseOrderItemResponse(
        Long id,
        Long productId,
        BigDecimal orderedQuantity,
        BigDecimal receivedQuantity,
        BigDecimal unitPurchasePrice,
        BigDecimal totalAmount
) {}
