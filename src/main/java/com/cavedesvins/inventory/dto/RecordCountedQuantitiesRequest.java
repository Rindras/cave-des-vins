package com.cavedesvins.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record RecordCountedQuantitiesRequest(@NotEmpty @Valid List<InventoryItemCountRequest> items) {}
