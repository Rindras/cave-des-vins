package com.cavedesvins.finance.repository;

import com.cavedesvins.finance.entity.RecurringExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RecurringExpenseRepository extends JpaRepository<RecurringExpense, Long> {
    List<RecurringExpense> findByActiveTrueAndNextDueDateLessThanEqual(LocalDate date);
}
