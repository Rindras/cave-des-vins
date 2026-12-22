package com.cavedesvins.purchase.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.purchase.dto.CreatePurchaseOrderRequest;
import com.cavedesvins.purchase.dto.PurchaseOrderResponse;
import com.cavedesvins.purchase.dto.ReceiveMerchandiseRequest;

public interface PurchaseService {
    PageResponse<PurchaseOrderResponse> findAll(int page, int size);
    PurchaseOrderResponse findById(Long id);
    PurchaseOrderResponse create(CreatePurchaseOrderRequest request);
    PurchaseOrderResponse confirm(Long id);
    PurchaseOrderResponse receiveMerchandise(Long id, ReceiveMerchandiseRequest request);
    PurchaseOrderResponse cancel(Long id);
}
