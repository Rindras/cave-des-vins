package com.cavedesvins.supplier.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSupplierRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 150) String contactPerson,
        @Size(max = 50) String phone,
        @Size(max = 255) String email,
        @Size(max = 500) String address,
        String notes
) {}
