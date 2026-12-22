package com.cavedesvins.payroll.repository;

import com.cavedesvins.payroll.entity.SalaryPayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface SalaryPaymentRepository extends JpaRepository<SalaryPayment, Long> {
    Page<SalaryPayment> findByEmployeeId(Long employeeId, Pageable pageable);
    Optional<SalaryPayment> findByEmployeeIdAndPeriodMonthAndPeriodYear(Long employeeId, int month, int year);

    @Query("SELECT COALESCE(SUM(p.netAmount), 0) FROM SalaryPayment p WHERE p.status = 'PAID' AND p.periodYear = :year AND p.periodMonth = :month")
    BigDecimal sumPaidForPeriod(int year, int month);
}
