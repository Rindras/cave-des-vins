package com.cavedesvins.sale.service.impl;

import com.cavedesvins.audit.enums.AuditAction;
import com.cavedesvins.audit.service.AuditService;
import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.exception.DuplicateOperationException;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.NumberGenerator;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.product.entity.Product;
import com.cavedesvins.product.service.ProductService;
import com.cavedesvins.sale.dto.*;
import com.cavedesvins.sale.entity.Sale;
import com.cavedesvins.sale.entity.SaleItem;
import com.cavedesvins.sale.enums.SaleStatus;
import com.cavedesvins.payment.repository.PaymentRepository;
import com.cavedesvins.sale.repository.SaleRepository;
import com.cavedesvins.sale.service.SaleService;
import com.cavedesvins.stock.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SaleServiceImpl implements SaleService {

    private final SaleRepository saleRepository;
    private final ProductService productService;
    private final StockService stockService;
    private final AuditService auditService;
    private final PaymentRepository paymentRepository;

    @Override
    public PageResponse<SaleResponse> findAll(int page, int size) {
        return PageResponse.from(
                saleRepository.findAll(new PageParams(page, size, "saleDate", "desc").toPageable())
                        .map(this::toResponse)
        );
    }

    @Override
    public SaleResponse findById(Long id) {
        return toResponse(findSaleById(id));
    }

    @Override
    @Transactional
    public SaleResponse create(CreateSaleRequest request) {
        if (request.operationUuid() != null) {
            saleRepository.findByOperationUuid(request.operationUuid()).ifPresent(existing -> {
                throw new DuplicateOperationException(request.operationUuid());
            });
        }

        Long userId = SecurityUtils.getCurrentUserId();
        Sale sale = Sale.builder()
                .saleNumber(NumberGenerator.generateSaleNumber())
                .operationUuid(request.operationUuid())
                .deviceId(request.deviceId())
                .userId(userId)
                .saleDate(request.saleDate() != null ? request.saleDate() : LocalDateTime.now())
                .discountAmount(request.discountAmount() != null ? request.discountAmount() : BigDecimal.ZERO)
                .notes(request.notes())
                .build();

        List<SaleItem> items = request.items().stream().map(itemReq -> {
            Product product = productService.findEntityById(itemReq.productId());
            if (!product.isActive()) {
                throw new BusinessException("INACTIVE_PRODUCT",
                        "Product is not active: " + product.getId(), HttpStatus.BAD_REQUEST);
            }
            BigDecimal itemDiscount = itemReq.discountAmount() != null ? itemReq.discountAmount() : BigDecimal.ZERO;
            BigDecimal lineTotal = product.getSellingPrice()
                    .multiply(itemReq.quantity()).subtract(itemDiscount);
            return SaleItem.builder()
                    .sale(sale)
                    .productId(product.getId())
                    .productNameSnapshot(product.getName())
                    .quantity(itemReq.quantity())
                    .unitPrice(product.getSellingPrice())
                    .purchaseCostSnapshot(product.getPurchasePrice())
                    .discountAmount(itemDiscount)
                    .totalAmount(lineTotal)
                    .build();
        }).collect(Collectors.toList());

        BigDecimal subtotal = items.stream().map(SaleItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal total = subtotal.subtract(sale.getDiscountAmount());

        sale.setSubtotal(subtotal);
        sale.setTotalAmount(total);
        sale.setItems(items);

        Sale saved = saleRepository.save(sale);

        // Deduct stock for each item (within same transaction)
        for (SaleItem item : saved.getItems()) {
            stockService.recordSaleDeduction(item.getProductId(), item.getQuantity(), saved.getId(), userId);
        }

        auditService.log(AuditAction.SALE_CREATED, "Sale", saved.getId(),
                "Sale created: " + saved.getSaleNumber(), userId);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public SaleResponse cancel(Long id, CancelSaleRequest request) {
        Sale sale = findSaleById(id);
        if (sale.getStatus() == SaleStatus.CANCELLED) {
            throw new BusinessException("ALREADY_CANCELLED", "Sale is already cancelled", HttpStatus.CONFLICT);
        }
        Long userId = SecurityUtils.getCurrentUserId();
        sale.setStatus(SaleStatus.CANCELLED);
        sale.setCancellationReason(request.reason());
        sale.setCancelledBy(userId);

        // Reverse stock movements
        for (SaleItem item : sale.getItems()) {
            stockService.recordSaleCancellation(item.getProductId(), item.getQuantity(), sale.getId(), userId);
        }

        SaleResponse response = toResponse(saleRepository.save(sale));
        auditService.log(AuditAction.SALE_CANCELLED, "Sale", id,
                "Sale cancelled: " + sale.getSaleNumber(), userId);
        return response;
    }

    private Sale findSaleById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale", id));
    }

    private SaleResponse toResponse(Sale s) {
        boolean canSeeCosts = SecurityUtils.hasAuthority("FINANCIAL_REPORT_READ");
        List<SaleItemResponse> items = s.getItems().stream()
                .map(i -> new SaleItemResponse(i.getId(), i.getProductId(), i.getProductNameSnapshot(),
                        i.getQuantity(), i.getUnitPrice(),
                        canSeeCosts ? i.getPurchaseCostSnapshot() : null,
                        i.getDiscountAmount(), i.getTotalAmount()))
                .collect(Collectors.toList());
        BigDecimal paid = paymentRepository.sumConfirmedAmountBySaleId(s.getId());
        BigDecimal remaining = s.getTotalAmount().subtract(paid).max(BigDecimal.ZERO);
        return new SaleResponse(s.getId(), s.getSaleNumber(), s.getOperationUuid(), s.getDeviceId(),
                s.getUserId(), s.getSaleDate(), s.getSubtotal(), s.getDiscountAmount(),
                s.getTotalAmount(), s.getStatus(), s.getCancellationReason(), s.getNotes(),
                s.getCreatedAt(), items, paid, remaining);
    }
}
