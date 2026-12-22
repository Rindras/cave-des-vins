package com.cavedesvins.finance.dto;

import com.cavedesvins.payment.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record PayExpenseRequest(
        @NotNull PaymentMethod paymentMethod,
        LocalDateTime paymentDate,
        Long cashRegisterId
) {}
