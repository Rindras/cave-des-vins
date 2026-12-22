package com.cavedesvins.stock.service.impl;

import com.cavedesvins.common.exception.InsufficientStockException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.stock.dto.CreateStockAdjustmentRequest;
import com.cavedesvins.stock.dto.StockBalanceResponse;
import com.cavedesvins.stock.dto.StockMovementResponse;
import com.cavedesvins.stock.entity.StockBalance;
import com.cavedesvins.stock.entity.StockMovement;
import com.cavedesvins.stock.enums.MovementType;
import com.cavedesvins.stock.enums.ReferenceType;
import com.cavedesvins.stock.repository.StockBalanceRepository;
import com.cavedesvins.stock.repository.StockMovementRepository;
import com.cavedesvins.stock.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockServiceImpl implements StockService {

    private final StockBalanceRepository stockBalanceRepository;
    private final StockMovementRepository stockMovementRepository;

    @Override
    public StockBalanceResponse getBalance(Long productId) {
        StockBalance balance = getOrCreateBalance(productId);
        return toBalanceResponse(balance);
    }

    @Override
    public List<StockBalanceResponse> getLowStockAlerts() {
        return stockBalanceRepository.findLowStockBalances().stream()
                .map(this::toBalanceResponse).collect(Collectors.toList());
    }

    @Override
    public PageResponse<StockMovementResponse> getMovements(int page, int size) {
        return PageResponse.from(
                stockMovementRepository.findAll(new PageParams(page, size, "movementDate", "desc").toPageable())
                        .map(this::toMovementResponse)
        );
    }

    @Override
    public PageResponse<StockMovementResponse> getMovementsByProduct(Long productId, int page, int size) {
        return PageResponse.from(
                stockMovementRepository.findByProductId(productId,
                        new PageParams(page, size, "movementDate", "desc").toPageable())
                        .map(this::toMovementResponse)
        );
    }

    @Override
    @Transactional
    public StockMovementResponse createAdjustment(CreateStockAdjustmentRequest request) {
        StockBalance balance = lockBalance(request.productId());
        BigDecimal before = balance.getQuantity();
        BigDecimal after = before.add(request.quantity());
        if (after.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientStockException(request.productId(), before, request.quantity().abs());
        }
        balance.setQuantity(after);
        balance.setUpdatedAt(LocalDateTime.now());
        stockBalanceRepository.save(balance);
        StockMovement movement = saveMovement(request.productId(), request.movementType(),
                request.quantity(), before, after, ReferenceType.MANUAL, null, request.reason(), null);
        return toMovementResponse(movement);
    }

    @Override
    @Transactional
    public void recordPurchaseReceipt(Long productId, BigDecimal quantity, Long purchaseOrderId, Long userId) {
        applyMovement(productId, quantity, MovementType.PURCHASE_RECEIPT,
                ReferenceType.PURCHASE_ORDER, purchaseOrderId, null, userId);
    }

    @Override
    @Transactional
    public void recordSaleDeduction(Long productId, BigDecimal quantity, Long saleId, Long userId) {
        StockBalance balance = lockBalance(productId);
        BigDecimal before = balance.getQuantity();
        BigDecimal after = before.subtract(quantity);
        if (after.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientStockException(productId, before, quantity);
        }
        balance.setQuantity(after);
        balance.setUpdatedAt(LocalDateTime.now());
        stockBalanceRepository.save(balance);
        saveMovement(productId, MovementType.SALE, quantity.negate(), before, after,
                ReferenceType.SALE, saleId, null, userId);
    }

    @Override
    @Transactional
    public void recordSaleCancellation(Long productId, BigDecimal quantity, Long saleId, Long userId) {
        applyMovement(productId, quantity, MovementType.SALE_CANCELLATION,
                ReferenceType.SALE, saleId, null, userId);
    }

    @Override
    @Transactional
    public void recordInventoryAdjustment(Long productId, BigDecimal newQuantity, Long sessionId, Long userId) {
        StockBalance balance = lockBalance(productId);
        BigDecimal before = balance.getQuantity();
        BigDecimal diff = newQuantity.subtract(before);
        balance.setQuantity(newQuantity);
        balance.setUpdatedAt(LocalDateTime.now());
        stockBalanceRepository.save(balance);
        saveMovement(productId, MovementType.INVENTORY_ADJUSTMENT, diff, before, newQuantity,
                ReferenceType.INVENTORY_SESSION, sessionId, "Inventory validation", userId);
    }

    private void applyMovement(Long productId, BigDecimal quantity, MovementType type,
                                ReferenceType refType, Long refId, String reason, Long userId) {
        StockBalance balance = lockBalance(productId);
        BigDecimal before = balance.getQuantity();
        BigDecimal after = before.add(quantity);
        balance.setQuantity(after);
        balance.setUpdatedAt(LocalDateTime.now());
        stockBalanceRepository.save(balance);
        saveMovement(productId, type, quantity, before, after, refType, refId, reason, userId);
    }

    private StockBalance lockBalance(Long productId) {
        return stockBalanceRepository.findByProductIdWithLock(productId)
                .orElseGet(() -> stockBalanceRepository.save(
                        StockBalance.builder().productId(productId).quantity(BigDecimal.ZERO).build()));
    }

    private StockBalance getOrCreateBalance(Long productId) {
        return stockBalanceRepository.findByProductId(productId)
                .orElseGet(() -> StockBalance.builder().productId(productId).quantity(BigDecimal.ZERO).build());
    }

    private StockMovement saveMovement(Long productId, MovementType type, BigDecimal qty,
                                       BigDecimal before, BigDecimal after,
                                       ReferenceType refType, Long refId, String reason, Long userId) {
        StockMovement movement = StockMovement.builder()
                .productId(productId)
                .movementType(type)
                .quantity(qty)
                .quantityBefore(before)
                .quantityAfter(after)
                .referenceType(refType)
                .referenceId(refId)
                .reason(reason)
                .userId(userId)
                .movementDate(LocalDateTime.now())
                .build();
        return stockMovementRepository.save(movement);
    }

    private StockBalanceResponse toBalanceResponse(StockBalance b) {
        return new StockBalanceResponse(b.getProductId(), b.getQuantity(), b.getUpdatedAt());
    }

    private StockMovementResponse toMovementResponse(StockMovement m) {
        return new StockMovementResponse(m.getId(), m.getProductId(), m.getMovementType(),
                m.getQuantity(), m.getQuantityBefore(), m.getQuantityAfter(),
                m.getReferenceType(), m.getReferenceId(), m.getReason(), m.getUserId(), m.getMovementDate());
    }
}
