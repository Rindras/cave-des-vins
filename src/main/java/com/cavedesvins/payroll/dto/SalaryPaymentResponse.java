package com.cavedesvins.payroll.dto;

import com.cavedesvins.payment.enums.PaymentMethod;
import com.cavedesvins.payroll.enums.SalaryPaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SalaryPaymentResponse(
        Long id,
        Long employeeId,
        int periodMonth,
        int periodYear,
        BigDecimal baseAmount,
        BigDecimal bonuses,
        BigDecimal deductions,
        BigDecimal netAmount,
        LocalDate paymentDate,
        SalaryPaymentStatus status,
        PaymentMethod paymentMethod,
        String notes,
        LocalDateTime createdAt
) {}
