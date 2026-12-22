package com.cavedesvins.payroll.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateSalaryRecordRequest(
        @NotNull Long employeeId,
        @NotNull @DecimalMin("0.00") BigDecimal baseSalary,
        @NotNull LocalDate effectiveFrom
) {}
