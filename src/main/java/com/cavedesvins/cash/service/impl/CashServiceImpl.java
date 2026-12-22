package com.cavedesvins.cash.service.impl;

import com.cavedesvins.cash.dto.*;
import com.cavedesvins.cash.entity.CashRegister;
import com.cavedesvins.cash.entity.CashSession;
import com.cavedesvins.cash.entity.FinancialTransaction;
import com.cavedesvins.cash.enums.CashSessionStatus;
import com.cavedesvins.cash.enums.TransactionType;
import com.cavedesvins.cash.repository.CashRegisterRepository;
import com.cavedesvins.cash.repository.CashSessionRepository;
import com.cavedesvins.cash.repository.FinancialTransactionRepository;
import com.cavedesvins.cash.service.CashService;
import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.SecurityUtils;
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
public class CashServiceImpl implements CashService {

    private final CashRegisterRepository cashRegisterRepository;
    private final CashSessionRepository cashSessionRepository;
    private final FinancialTransactionRepository transactionRepository;

    @Override
    public List<CashRegisterResponse> findAllRegisters() {
        return cashRegisterRepository.findByActiveTrue().stream().map(this::toRegisterResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CashRegisterResponse createRegister(CreateCashRegisterRequest request) {
        return toRegisterResponse(cashRegisterRepository.save(
                CashRegister.builder().name(request.name()).registerType(request.registerType()).build()));
    }

    @Override
    @Transactional
    public CashSessionResponse openSession(OpenCashSessionRequest request) {
        cashSessionRepository.findByCashRegisterIdAndStatus(request.cashRegisterId(), CashSessionStatus.OPEN)
                .ifPresent(s -> { throw new BusinessException("SESSION_ALREADY_OPEN",
                        "A session is already open for this register", HttpStatus.CONFLICT); });
        CashSession session = CashSession.builder()
                .cashRegisterId(request.cashRegisterId())
                .openedBy(SecurityUtils.getCurrentUserId())
                .openingBalance(request.openingBalance())
                .openedAt(LocalDateTime.now())
                .build();
        return toSessionResponse(cashSessionRepository.save(session));
    }

    @Override
    @Transactional
    public CashSessionResponse closeSession(Long sessionId, CloseCashSessionRequest request) {
        CashSession session = cashSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("CashSession", sessionId));
        if (session.getStatus() == CashSessionStatus.CLOSED) {
            throw new BusinessException("SESSION_ALREADY_CLOSED", "Session is already closed", HttpStatus.CONFLICT);
        }
        BigDecimal expected = transactionRepository.sumByCashRegisterIdSince(
                session.getCashRegisterId(), session.getOpenedAt())
                .add(session.getOpeningBalance());
        BigDecimal diff = request.closingBalance().subtract(expected);
        session.setClosingBalance(request.closingBalance());
        session.setExpectedBalance(expected);
        session.setDifference(diff);
        session.setClosedBy(SecurityUtils.getCurrentUserId());
        session.setClosedAt(LocalDateTime.now());
        session.setStatus(CashSessionStatus.CLOSED);
        return toSessionResponse(cashSessionRepository.save(session));
    }

    @Override
    public PageResponse<CashSessionResponse> findSessions(int page, int size) {
        return PageResponse.from(
                cashSessionRepository.findAll(new PageParams(page, size, "openedAt", "desc").toPageable())
                        .map(this::toSessionResponse)
        );
    }

    @Override
    public PageResponse<FinancialTransactionResponse> findTransactions(int page, int size) {
        return PageResponse.from(
                transactionRepository.findAll(new PageParams(page, size, "transactionDate", "desc").toPageable())
                        .map(t -> new FinancialTransactionResponse(t.getId(), t.getCashRegisterId(),
                                t.getTransactionType(), t.getAmount(), t.getTransactionDate(),
                                t.getReferenceType(), t.getReferenceId(), t.getDescription(), t.getUserId()))
        );
    }

    @Override
    @Transactional
    public void recordTransaction(TransactionType type, BigDecimal amount,
                                  String referenceType, Long referenceId, String description, Long userId) {
        cashSessionRepository.findFirstByStatus(CashSessionStatus.OPEN).ifPresent(session ->
                transactionRepository.save(FinancialTransaction.builder()
                        .cashRegisterId(session.getCashRegisterId())
                        .transactionType(type)
                        .amount(amount)
                        .transactionDate(LocalDateTime.now())
                        .referenceType(referenceType)
                        .referenceId(referenceId)
                        .description(description)
                        .userId(userId)
                        .build()));
    }

    private CashRegisterResponse toRegisterResponse(CashRegister r) {
        return new CashRegisterResponse(r.getId(), r.getName(), r.getRegisterType(), r.isActive());
    }

    private CashSessionResponse toSessionResponse(CashSession s) {
        return new CashSessionResponse(s.getId(), s.getCashRegisterId(), s.getOpenedBy(),
                s.getOpeningBalance(), s.getOpenedAt(), s.getClosingBalance(),
                s.getExpectedBalance(), s.getDifference(), s.getClosedBy(), s.getClosedAt(), s.getStatus());
    }
}
