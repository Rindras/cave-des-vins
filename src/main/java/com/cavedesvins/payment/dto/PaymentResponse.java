package com.cavedesvins.payment.dto;

import com.cavedesvins.payment.enums.PaymentMethod;
import com.cavedesvins.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long saleId,
        PaymentMethod paymentMethod,
        BigDecimal amount,
        LocalDateTime paymentDate,
        String reference,
        PaymentStatus status,
        Long createdBy,
        LocalDateTime createdAt
) {}
