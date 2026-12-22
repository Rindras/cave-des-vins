package com.cavedesvins.inventory.dto;

import java.math.BigDecimal;

public record InventoryItemResponse(
        Long id,
        Long productId,
        BigDecimal theoreticalQuantity,
        BigDecimal countedQuantity,
        BigDecimal difference,
        String notes
) {}
