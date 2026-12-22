package com.cavedesvins.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank @Size(max = 100) String sku,
        @Size(max = 100) String barcode,
        @NotBlank @Size(max = 255) String name,
        String description,
        Long categoryId,
        @NotNull @DecimalMin("0.00") BigDecimal purchasePrice,
        @NotNull @DecimalMin("0.00") BigDecimal sellingPrice,
        @Size(max = 50) String unit,
        @DecimalMin("0.000") BigDecimal minimumStock
) {}
