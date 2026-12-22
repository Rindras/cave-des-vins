package com.cavedesvins.purchase.dto;

import com.cavedesvins.purchase.enums.PurchaseOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseOrderResponse(
        Long id,
        String orderNumber,
        Long supplierId,
        LocalDate orderDate,
        LocalDate expectedDeliveryDate,
        PurchaseOrderStatus status,
        BigDecimal totalAmount,
        String notes,
        Long createdBy,
        LocalDateTime createdAt,
        List<PurchaseOrderItemResponse> items
) {}
