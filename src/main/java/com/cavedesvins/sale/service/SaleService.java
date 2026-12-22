package com.cavedesvins.sale.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.sale.dto.CancelSaleRequest;
import com.cavedesvins.sale.dto.CreateSaleRequest;
import com.cavedesvins.sale.dto.SaleResponse;

public interface SaleService {
    PageResponse<SaleResponse> findAll(int page, int size);
    SaleResponse findById(Long id);
    SaleResponse create(CreateSaleRequest request);
    SaleResponse cancel(Long id, CancelSaleRequest request);
}
