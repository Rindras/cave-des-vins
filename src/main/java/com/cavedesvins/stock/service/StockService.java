package com.cavedesvins.stock.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.stock.dto.CreateStockAdjustmentRequest;
import com.cavedesvins.stock.dto.StockBalanceResponse;
import com.cavedesvins.stock.dto.StockMovementResponse;

import java.math.BigDecimal;
import java.util.List;

public interface StockService {
    StockBalanceResponse getBalance(Long productId);
    List<StockBalanceResponse> getLowStockAlerts();
    PageResponse<StockMovementResponse> getMovements(int page, int size);
    PageResponse<StockMovementResponse> getMovementsByProduct(Long productId, int page, int size);
    StockMovementResponse createAdjustment(CreateStockAdjustmentRequest request);

    void recordPurchaseReceipt(Long productId, BigDecimal quantity, Long purchaseOrderId, Long userId);
    void recordSaleDeduction(Long productId, BigDecimal quantity, Long saleId, Long userId);
    void recordSaleCancellation(Long productId, BigDecimal quantity, Long saleId, Long userId);
    void recordInventoryAdjustment(Long productId, BigDecimal newQuantity, Long sessionId, Long userId);
}
