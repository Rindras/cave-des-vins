package com.cavedesvins.employee.dto;

import com.cavedesvins.employee.enums.EmploymentStatus;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateEmployeeRequest(
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Size(max = 50) String phone,
        @Size(max = 255) String email,
        @Size(max = 500) String address,
        LocalDate hireDate,
        LocalDate terminationDate,
        EmploymentStatus employmentStatus,
        String notes
) {}
