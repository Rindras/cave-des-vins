package com.cavedesvins.sale.dto;

import jakarta.validation.constraints.NotBlank;

public record CancelSaleRequest(@NotBlank String reason) {}
