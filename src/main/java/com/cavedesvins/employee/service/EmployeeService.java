package com.cavedesvins.employee.service;

import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.employee.dto.CreateEmployeeRequest;
import com.cavedesvins.employee.dto.EmployeeResponse;
import com.cavedesvins.employee.dto.UpdateEmployeeRequest;

public interface EmployeeService {
    PageResponse<EmployeeResponse> findAll(int page, int size);
    EmployeeResponse findById(Long id);
    EmployeeResponse create(CreateEmployeeRequest request);
    EmployeeResponse update(Long id, UpdateEmployeeRequest request);
}
