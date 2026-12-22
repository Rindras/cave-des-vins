package com.cavedesvins.employee.dto;

import com.cavedesvins.employee.enums.EmploymentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String phone,
        String email,
        String address,
        LocalDate hireDate,
        LocalDate terminationDate,
        EmploymentStatus employmentStatus,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
