package com.cavedesvins.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ReceiveMerchandiseRequest(
        @NotEmpty @Valid List<ReceiveItemRequest> items,
        String notes
) {}
