package com.cavedesvins.payroll.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SalaryRecordResponse(
        Long id,
        Long employeeId,
        BigDecimal baseSalary,
        LocalDate effectiveFrom,
        LocalDate effectiveUntil,
        boolean active,
        LocalDateTime createdAt
) {}
