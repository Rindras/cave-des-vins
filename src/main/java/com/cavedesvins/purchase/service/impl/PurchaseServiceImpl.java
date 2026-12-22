package com.cavedesvins.purchase.service.impl;

import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.NumberGenerator;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.purchase.dto.*;
import com.cavedesvins.purchase.entity.PurchaseOrder;
import com.cavedesvins.purchase.entity.PurchaseOrderItem;
import com.cavedesvins.purchase.enums.PurchaseOrderStatus;
import com.cavedesvins.purchase.repository.PurchaseOrderRepository;
import com.cavedesvins.purchase.service.PurchaseService;
import com.cavedesvins.stock.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final StockService stockService;

    @Override
    public PageResponse<PurchaseOrderResponse> findAll(int page, int size) {
        return PageResponse.from(
                purchaseOrderRepository.findAll(new PageParams(page, size, "createdAt", "desc").toPageable())
                        .map(this::toResponse)
        );
    }

    @Override
    public PurchaseOrderResponse findById(Long id) {
        return toResponse(findOrderById(id));
    }

    @Override
    @Transactional
    public PurchaseOrderResponse create(CreatePurchaseOrderRequest request) {
        PurchaseOrder order = PurchaseOrder.builder()
                .orderNumber(NumberGenerator.generatePurchaseOrderNumber())
                .supplierId(request.supplierId())
                .orderDate(request.orderDate())
                .expectedDeliveryDate(request.expectedDeliveryDate())
                .notes(request.notes())
                .createdBy(SecurityUtils.getCurrentUserId())
                .build();

        List<PurchaseOrderItem> items = request.items().stream().map(itemReq -> {
            BigDecimal total = itemReq.unitPurchasePrice().multiply(itemReq.orderedQuantity());
            return PurchaseOrderItem.builder()
                    .purchaseOrder(order)
                    .productId(itemReq.productId())
                    .orderedQuantity(itemReq.orderedQuantity())
                    .unitPurchasePrice(itemReq.unitPurchasePrice())
                    .totalAmount(total)
                    .build();
        }).collect(Collectors.toList());

        order.setItems(items);
        order.setTotalAmount(items.stream().map(PurchaseOrderItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        return toResponse(purchaseOrderRepository.save(order));
    }

    @Override
    @Transactional
    public PurchaseOrderResponse confirm(Long id) {
        PurchaseOrder order = findOrderById(id);
        if (order.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new BusinessException("INVALID_STATUS", "Only DRAFT orders can be confirmed", HttpStatus.CONFLICT);
        }
        order.setStatus(PurchaseOrderStatus.CONFIRMED);
        return toResponse(purchaseOrderRepository.save(order));
    }

    @Override
    @Transactional
    public PurchaseOrderResponse receiveMerchandise(Long id, ReceiveMerchandiseRequest request) {
        PurchaseOrder order = findOrderById(id);
        if (order.getStatus() == PurchaseOrderStatus.CANCELLED || order.getStatus() == PurchaseOrderStatus.RECEIVED) {
            throw new BusinessException("INVALID_STATUS", "Cannot receive merchandise for order in status: " + order.getStatus(), HttpStatus.CONFLICT);
        }

        Map<Long, PurchaseOrderItem> itemsById = order.getItems().stream()
                .collect(Collectors.toMap(PurchaseOrderItem::getId, i -> i));

        for (ReceiveItemRequest itemReq : request.items()) {
            PurchaseOrderItem item = itemsById.get(itemReq.itemId());
            if (item == null) throw new ResourceNotFoundException("PurchaseOrderItem", itemReq.itemId());

            BigDecimal newReceived = item.getReceivedQuantity().add(itemReq.receivedQuantity());
            if (newReceived.compareTo(item.getOrderedQuantity()) > 0) {
                throw new BusinessException("EXCESS_QUANTITY",
                        "Received quantity exceeds ordered quantity for item " + item.getId(), HttpStatus.BAD_REQUEST);
            }
            item.setReceivedQuantity(newReceived);

            stockService.recordPurchaseReceipt(item.getProductId(), itemReq.receivedQuantity(),
                    id, SecurityUtils.getCurrentUserId());
        }

        boolean allReceived = order.getItems().stream()
                .allMatch(i -> i.getReceivedQuantity().compareTo(i.getOrderedQuantity()) >= 0);
        order.setStatus(allReceived ? PurchaseOrderStatus.RECEIVED : PurchaseOrderStatus.PARTIALLY_RECEIVED);

        return toResponse(purchaseOrderRepository.save(order));
    }

    @Override
    @Transactional
    public PurchaseOrderResponse cancel(Long id) {
        PurchaseOrder order = findOrderById(id);
        if (order.getStatus() == PurchaseOrderStatus.RECEIVED) {
            throw new BusinessException("INVALID_STATUS", "Cannot cancel a fully received order", HttpStatus.CONFLICT);
        }
        order.setStatus(PurchaseOrderStatus.CANCELLED);
        return toResponse(purchaseOrderRepository.save(order));
    }

    private PurchaseOrder findOrderById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", id));
    }

    private PurchaseOrderResponse toResponse(PurchaseOrder o) {
        List<PurchaseOrderItemResponse> items = o.getItems().stream()
                .map(i -> new PurchaseOrderItemResponse(i.getId(), i.getProductId(),
                        i.getOrderedQuantity(), i.getReceivedQuantity(),
                        i.getUnitPurchasePrice(), i.getTotalAmount()))
                .collect(Collectors.toList());
        return new PurchaseOrderResponse(o.getId(), o.getOrderNumber(), o.getSupplierId(),
                o.getOrderDate(), o.getExpectedDeliveryDate(), o.getStatus(),
                o.getTotalAmount(), o.getNotes(), o.getCreatedBy(), o.getCreatedAt(), items);
    }
}
