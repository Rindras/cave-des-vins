package com.cavedesvins.sale.dto;

import com.cavedesvins.sale.enums.SaleStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(
        Long id,
        String saleNumber,
        String operationUuid,
        String deviceId,
        Long userId,
        LocalDateTime saleDate,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        SaleStatus status,
        String cancellationReason,
        String notes,
        LocalDateTime createdAt,
        List<SaleItemResponse> items,
        BigDecimal paidAmount,
        BigDecimal remainingBalance
) {}
