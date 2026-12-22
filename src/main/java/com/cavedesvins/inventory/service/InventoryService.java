package com.cavedesvins.inventory.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.inventory.dto.CreateInventorySessionRequest;
import com.cavedesvins.inventory.dto.InventorySessionResponse;
import com.cavedesvins.inventory.dto.RecordCountedQuantitiesRequest;

public interface InventoryService {
    PageResponse<InventorySessionResponse> findAll(int page, int size);
    InventorySessionResponse findById(Long id);
    InventorySessionResponse create(CreateInventorySessionRequest request);
    InventorySessionResponse start(Long id);
    InventorySessionResponse recordCounts(Long id, RecordCountedQuantitiesRequest request);
    InventorySessionResponse validate(Long id);
    InventorySessionResponse cancel(Long id);
}
