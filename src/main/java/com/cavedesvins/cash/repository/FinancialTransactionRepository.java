package com.cavedesvins.cash.repository;

import com.cavedesvins.cash.entity.FinancialTransaction;
import com.cavedesvins.cash.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, Long> {
    Page<FinancialTransaction> findByCashRegisterId(Long registerId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM FinancialTransaction t WHERE t.cashRegisterId = :registerId AND t.transactionDate >= :since")
    BigDecimal sumByCashRegisterIdSince(Long registerId, LocalDateTime since);
}
