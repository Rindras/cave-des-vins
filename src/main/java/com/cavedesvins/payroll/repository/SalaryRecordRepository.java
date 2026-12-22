package com.cavedesvins.payroll.repository;

import com.cavedesvins.payroll.entity.SalaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalaryRecordRepository extends JpaRepository<SalaryRecord, Long> {
    List<SalaryRecord> findByEmployeeIdOrderByEffectiveFromDesc(Long employeeId);
    Optional<SalaryRecord> findByEmployeeIdAndActiveTrue(Long employeeId);
}
