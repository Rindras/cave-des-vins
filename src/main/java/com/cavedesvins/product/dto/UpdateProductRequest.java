package com.cavedesvins.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateProductRequest(
        @Size(max = 100) String barcode,
        @Size(max = 255) String name,
        String description,
        Long categoryId,
        @DecimalMin("0.00") BigDecimal purchasePrice,
        @DecimalMin("0.00") BigDecimal sellingPrice,
        @Size(max = 50) String unit,
        @DecimalMin("0.000") BigDecimal minimumStock,
        String priceChangeReason
) {}
