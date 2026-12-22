package com.cavedesvins.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String sku,
        String barcode,
        String name,
        String description,
        Long categoryId,
        BigDecimal purchasePrice,
        BigDecimal sellingPrice,
        String unit,
        BigDecimal minimumStock,
        boolean active,
        Long version,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
