package com.cavedesvins.inventory.service.impl;

import com.cavedesvins.audit.enums.AuditAction;
import com.cavedesvins.audit.service.AuditService;
import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.NumberGenerator;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.inventory.dto.*;
import com.cavedesvins.inventory.entity.InventoryItem;
import com.cavedesvins.inventory.entity.InventorySession;
import com.cavedesvins.inventory.enums.InventoryStatus;
import com.cavedesvins.inventory.repository.InventorySessionRepository;
import com.cavedesvins.inventory.service.InventoryService;
import com.cavedesvins.stock.dto.StockBalanceResponse;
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
public class InventoryServiceImpl implements InventoryService {

    private final InventorySessionRepository sessionRepository;
    private final StockService stockService;
    private final AuditService auditService;

    @Override
    public PageResponse<InventorySessionResponse> findAll(int page, int size) {
        return PageResponse.from(
                sessionRepository.findAll(new PageParams(page, size, "createdAt", "desc").toPageable())
                        .map(this::toResponse)
        );
    }

    @Override
    public InventorySessionResponse findById(Long id) {
        return toResponse(findSessionById(id));
    }

    @Override
    @Transactional
    public InventorySessionResponse create(CreateInventorySessionRequest request) {
        InventorySession session = InventorySession.builder()
                .inventoryNumber(NumberGenerator.generateInventoryNumber())
                .createdBy(SecurityUtils.getCurrentUserId())
                .notes(request.notes())
                .build();
        return toResponse(sessionRepository.save(session));
    }

    @Override
    @Transactional
    public InventorySessionResponse start(Long id) {
        InventorySession session = findSessionById(id);
        assertStatus(session, InventoryStatus.DRAFT, "start");
        session.setStatus(InventoryStatus.IN_PROGRESS);
        session.setStartedAt(LocalDateTime.now());
        return toResponse(sessionRepository.save(session));
    }

    @Override
    @Transactional
    public InventorySessionResponse recordCounts(Long id, RecordCountedQuantitiesRequest request) {
        InventorySession session = findSessionById(id);
        if (session.getStatus() != InventoryStatus.IN_PROGRESS && session.getStatus() != InventoryStatus.DRAFT) {
            throw new BusinessException("INVALID_STATUS", "Cannot record counts for session in status: " + session.getStatus(), HttpStatus.CONFLICT);
        }

        for (InventoryItemCountRequest countReq : request.items()) {
            StockBalanceResponse balance = stockService.getBalance(countReq.productId());
            BigDecimal theoretical = balance.quantity();
            BigDecimal counted = countReq.countedQuantity();
            BigDecimal diff = counted.subtract(theoretical);

            InventoryItem existingItem = session.getItems().stream()
                    .filter(i -> i.getProductId().equals(countReq.productId()))
                    .findFirst().orElse(null);

            if (existingItem != null) {
                existingItem.setCountedQuantity(counted);
                existingItem.setDifference(diff);
                existingItem.setNotes(countReq.notes());
            } else {
                InventoryItem item = InventoryItem.builder()
                        .session(session)
                        .productId(countReq.productId())
                        .theoreticalQuantity(theoretical)
                        .countedQuantity(counted)
                        .difference(diff)
                        .notes(countReq.notes())
                        .build();
                session.getItems().add(item);
            }
        }
        return toResponse(sessionRepository.save(session));
    }

    @Override
    @Transactional
    public InventorySessionResponse validate(Long id) {
        InventorySession session = findSessionById(id);
        assertStatus(session, InventoryStatus.IN_PROGRESS, "validate");
        Long userId = SecurityUtils.getCurrentUserId();

        // Apply adjustments atomically
        for (InventoryItem item : session.getItems()) {
            if (item.getCountedQuantity() != null
                    && item.getCountedQuantity().compareTo(item.getTheoreticalQuantity()) != 0) {
                stockService.recordInventoryAdjustment(item.getProductId(),
                        item.getDifference(), id, userId);
            }
        }

        session.setStatus(InventoryStatus.COMPLETED);
        session.setCompletedAt(LocalDateTime.now());
        session.setValidatedBy(userId);
        InventorySessionResponse response = toResponse(sessionRepository.save(session));
        auditService.log(AuditAction.INVENTORY_VALIDATED, "InventorySession", id,
                "Inventory validated: " + session.getInventoryNumber(), userId);
        return response;
    }

    @Override
    @Transactional
    public InventorySessionResponse cancel(Long id) {
        InventorySession session = findSessionById(id);
        if (session.getStatus() == InventoryStatus.COMPLETED) {
            throw new BusinessException("INVALID_STATUS", "Cannot cancel a completed inventory", HttpStatus.CONFLICT);
        }
        session.setStatus(InventoryStatus.CANCELLED);
        return toResponse(sessionRepository.save(session));
    }

    private InventorySession findSessionById(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InventorySession", id));
    }

    private void assertStatus(InventorySession session, InventoryStatus expected, String operation) {
        if (session.getStatus() != expected) {
            throw new BusinessException("INVALID_STATUS",
                    "Cannot " + operation + " session in status: " + session.getStatus(), HttpStatus.CONFLICT);
        }
    }

    private InventorySessionResponse toResponse(InventorySession s) {
        List<InventoryItemResponse> items = s.getItems().stream()
                .map(i -> new InventoryItemResponse(i.getId(), i.getProductId(),
                        i.getTheoreticalQuantity(), i.getCountedQuantity(),
                        i.getDifference(), i.getNotes()))
                .collect(Collectors.toList());
        return new InventorySessionResponse(s.getId(), s.getInventoryNumber(), s.getStatus(),
                s.getStartedAt(), s.getCompletedAt(), s.getCreatedBy(), s.getValidatedBy(),
                s.getNotes(), s.getCreatedAt(), items);
    }
}
