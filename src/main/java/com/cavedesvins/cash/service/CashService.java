package com.cavedesvins.cash.service;

import com.cavedesvins.cash.dto.*;
import com.cavedesvins.cash.enums.TransactionType;
import com.cavedesvins.common.response.PageResponse;

import java.math.BigDecimal;
import java.util.List;

public interface CashService {
    List<CashRegisterResponse> findAllRegisters();
    CashRegisterResponse createRegister(CreateCashRegisterRequest request);
    CashSessionResponse openSession(OpenCashSessionRequest request);
    CashSessionResponse closeSession(Long sessionId, CloseCashSessionRequest request);
    PageResponse<CashSessionResponse> findSessions(int page, int size);
    PageResponse<FinancialTransactionResponse> findTransactions(int page, int size);
    void recordTransaction(Long cashRegisterId, TransactionType type, BigDecimal amount,
                           String referenceType, Long referenceId, String description, Long userId);
}
