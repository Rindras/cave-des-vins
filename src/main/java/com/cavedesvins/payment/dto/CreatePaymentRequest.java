package com.cavedesvins.payment.dto;

import com.cavedesvins.payment.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreatePaymentRequest(
        @NotNull Long saleId,
        @NotNull PaymentMethod paymentMethod,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        LocalDateTime paymentDate,
        String reference,
        Long cashRegisterId
) {}
