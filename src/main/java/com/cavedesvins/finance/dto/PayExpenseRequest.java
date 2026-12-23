package com.cavedesvins.finance.dto;

import com.cavedesvins.payment.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PayExpenseRequest(
        @NotNull PaymentMethod paymentMethod,
        LocalDateTime paymentDate,
        @DecimalMin("0.01") BigDecimal amount
) {}
