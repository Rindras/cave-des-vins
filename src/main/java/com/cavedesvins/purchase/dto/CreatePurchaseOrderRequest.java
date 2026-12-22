package com.cavedesvins.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreatePurchaseOrderRequest(
        @NotNull Long supplierId,
        @NotNull LocalDate orderDate,
        LocalDate expectedDeliveryDate,
        String notes,
        @NotEmpty @Valid List<CreatePurchaseOrderItemRequest> items
) {}
