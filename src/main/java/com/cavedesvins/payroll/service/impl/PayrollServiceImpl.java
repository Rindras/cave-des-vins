package com.cavedesvins.payroll.service.impl;

import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.exception.ConflictException;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.payroll.dto.*;
import com.cavedesvins.payroll.entity.SalaryPayment;
import com.cavedesvins.payroll.entity.SalaryRecord;
import com.cavedesvins.payroll.enums.SalaryPaymentStatus;
import com.cavedesvins.payroll.repository.SalaryPaymentRepository;
import com.cavedesvins.payroll.repository.SalaryRecordRepository;
import com.cavedesvins.payroll.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PayrollServiceImpl implements PayrollService {

    private final SalaryPaymentRepository salaryPaymentRepository;
    private final SalaryRecordRepository salaryRecordRepository;

    @Override
    public PageResponse<SalaryPaymentResponse> findAll(int page, int size) {
        return PageResponse.from(
                salaryPaymentRepository.findAll(new PageParams(page, size, "periodYear", "desc").toPageable())
                        .map(this::toPaymentResponse)
        );
    }

    @Override
    public SalaryPaymentResponse findById(Long id) {
        return toPaymentResponse(findPaymentById(id));
    }

    @Override
    @Transactional
    public SalaryPaymentResponse createPayment(CreateSalaryPaymentRequest request) {
        salaryPaymentRepository.findByEmployeeIdAndPeriodMonthAndPeriodYear(
                request.employeeId(), request.periodMonth(), request.periodYear())
                .ifPresent(p -> { throw new ConflictException("DUPLICATE_PAYMENT",
                        "Salary already paid for this period"); });

        SalaryRecord record = salaryRecordRepository.findByEmployeeIdAndActiveTrue(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("SalaryRecord", "employeeId", request.employeeId()));

        BigDecimal bonuses = request.bonuses() != null ? request.bonuses() : BigDecimal.ZERO;
        BigDecimal deductions = request.deductions() != null ? request.deductions() : BigDecimal.ZERO;
        BigDecimal net = record.getBaseSalary().add(bonuses).subtract(deductions);

        SalaryPayment payment = SalaryPayment.builder()
                .employeeId(request.employeeId())
                .salaryRecordId(record.getId())
                .periodMonth(request.periodMonth())
                .periodYear(request.periodYear())
                .baseAmount(record.getBaseSalary())
                .bonuses(bonuses)
                .deductions(deductions)
                .netAmount(net)
                .paymentMethod(request.paymentMethod())
                .notes(request.notes())
                .createdBy(SecurityUtils.getCurrentUserId())
                .build();
        return toPaymentResponse(salaryPaymentRepository.save(payment));
    }

    @Override
    @Transactional
    public SalaryPaymentResponse confirmPayment(Long id) {
        SalaryPayment payment = findPaymentById(id);
        if (payment.getStatus() != SalaryPaymentStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS", "Payment is not in PENDING state", HttpStatus.CONFLICT);
        }
        payment.setStatus(SalaryPaymentStatus.PAID);
        payment.setPaymentDate(LocalDate.now());
        return toPaymentResponse(salaryPaymentRepository.save(payment));
    }

    @Override
    @Transactional
    public SalaryRecordResponse createSalaryRecord(CreateSalaryRecordRequest request) {
        salaryRecordRepository.findByEmployeeIdAndActiveTrue(request.employeeId()).ifPresent(existing -> {
            existing.setActive(false);
            existing.setEffectiveUntil(request.effectiveFrom().minusDays(1));
            salaryRecordRepository.save(existing);
        });
        SalaryRecord record = SalaryRecord.builder()
                .employeeId(request.employeeId())
                .baseSalary(request.baseSalary())
                .effectiveFrom(request.effectiveFrom())
                .createdBy(SecurityUtils.getCurrentUserId())
                .build();
        return toRecordResponse(salaryRecordRepository.save(record));
    }

    @Override
    public List<SalaryRecordResponse> getSalaryHistory(Long employeeId) {
        return salaryRecordRepository.findByEmployeeIdOrderByEffectiveFromDesc(employeeId).stream()
                .map(this::toRecordResponse).collect(Collectors.toList());
    }

    private SalaryPayment findPaymentById(Long id) {
        return salaryPaymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SalaryPayment", id));
    }

    private SalaryPaymentResponse toPaymentResponse(SalaryPayment p) {
        return new SalaryPaymentResponse(p.getId(), p.getEmployeeId(), p.getPeriodMonth(),
                p.getPeriodYear(), p.getBaseAmount(), p.getBonuses(), p.getDeductions(),
                p.getNetAmount(), p.getPaymentDate(), p.getStatus(), p.getPaymentMethod(),
                p.getNotes(), p.getCreatedAt());
    }

    private SalaryRecordResponse toRecordResponse(SalaryRecord r) {
        return new SalaryRecordResponse(r.getId(), r.getEmployeeId(), r.getBaseSalary(),
                r.getEffectiveFrom(), r.getEffectiveUntil(), r.isActive(), r.getCreatedAt());
    }
}
