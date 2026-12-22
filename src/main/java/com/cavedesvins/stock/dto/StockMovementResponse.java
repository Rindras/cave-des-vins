package com.cavedesvins.stock.dto;

import com.cavedesvins.stock.enums.MovementType;
import com.cavedesvins.stock.enums.ReferenceType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockMovementResponse(
        Long id,
        Long productId,
        MovementType movementType,
        BigDecimal quantity,
        BigDecimal quantityBefore,
        BigDecimal quantityAfter,
        ReferenceType referenceType,
        Long referenceId,
        String reason,
        Long userId,
        LocalDateTime movementDate
) {}
