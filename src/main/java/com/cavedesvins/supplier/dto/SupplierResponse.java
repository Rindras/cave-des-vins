package com.cavedesvins.supplier.dto;

import java.time.LocalDateTime;

public record SupplierResponse(
        Long id,
        String name,
        String contactPerson,
        String phone,
        String email,
        String address,
        String notes,
        boolean active,
        LocalDateTime createdAt
) {}
