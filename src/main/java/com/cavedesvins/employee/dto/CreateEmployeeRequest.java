package com.cavedesvins.employee.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateEmployeeRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 50) String phone,
        @Size(max = 255) String email,
        @Size(max = 500) String address,
        LocalDate hireDate,
        String notes
) {}
