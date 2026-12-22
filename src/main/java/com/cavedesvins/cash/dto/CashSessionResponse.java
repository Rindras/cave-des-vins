package com.cavedesvins.cash.dto;

import com.cavedesvins.cash.enums.CashSessionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CashSessionResponse(
        Long id,
        Long cashRegisterId,
        Long openedBy,
        BigDecimal openingBalance,
        LocalDateTime openedAt,
        BigDecimal closingBalance,
        BigDecimal expectedBalance,
        BigDecimal difference,
        Long closedBy,
        LocalDateTime closedAt,
        CashSessionStatus status
) {}
