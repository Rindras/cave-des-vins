package com.cavedesvins.supplier.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.supplier.dto.CreateSupplierRequest;
import com.cavedesvins.supplier.dto.SupplierResponse;
import com.cavedesvins.supplier.dto.UpdateSupplierRequest;

public interface SupplierService {
    PageResponse<SupplierResponse> findAll(int page, int size);
    SupplierResponse findById(Long id);
    SupplierResponse create(CreateSupplierRequest request);
    SupplierResponse update(Long id, UpdateSupplierRequest request);
}
