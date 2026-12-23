package com.cavedesvins.finance.repository;

import com.cavedesvins.finance.entity.Expense;
import com.cavedesvins.finance.enums.ExpenseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    Page<Expense> findByStatus(ExpenseStatus status, Pageable pageable);
    Page<Expense> findByExpenseDateBetween(LocalDate from, LocalDate to, Pageable pageable);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.status = 'PAID' AND e.expenseDate BETWEEN :from AND :to")
    BigDecimal sumPaidBetween(LocalDate from, LocalDate to);

    @Modifying
    @Query("UPDATE Expense e SET e.status = com.cavedesvins.finance.enums.ExpenseStatus.OVERDUE " +
           "WHERE e.status IN (com.cavedesvins.finance.enums.ExpenseStatus.PENDING, " +
           "                   com.cavedesvins.finance.enums.ExpenseStatus.PARTIALLY_PAID) " +
           "AND e.dueDate < :today")
    int markOverdue(LocalDate today);
}
