package com.cavedesvins.payroll.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.payroll.dto.*;

import java.util.List;

public interface PayrollService {
    PageResponse<SalaryPaymentResponse> findAll(int page, int size);
    SalaryPaymentResponse findById(Long id);
    SalaryPaymentResponse createPayment(CreateSalaryPaymentRequest request);
    SalaryPaymentResponse confirmPayment(Long id);
    SalaryRecordResponse createSalaryRecord(CreateSalaryRecordRequest request);
    List<SalaryRecordResponse> getSalaryHistory(Long employeeId);
}
