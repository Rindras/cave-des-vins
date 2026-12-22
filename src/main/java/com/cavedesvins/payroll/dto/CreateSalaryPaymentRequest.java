package com.cavedesvins.payroll.dto;

import com.cavedesvins.payment.enums.PaymentMethod;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateSalaryPaymentRequest(
        @NotNull Long employeeId,
        @NotNull @Min(1) @Max(12) int periodMonth,
        @NotNull int periodYear,
        BigDecimal bonuses,
        BigDecimal deductions,
        @NotNull PaymentMethod paymentMethod,
        String notes
) {}
