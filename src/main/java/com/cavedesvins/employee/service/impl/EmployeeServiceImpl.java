package com.cavedesvins.employee.service.impl;

import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.employee.dto.CreateEmployeeRequest;
import com.cavedesvins.employee.dto.EmployeeResponse;
import com.cavedesvins.employee.dto.UpdateEmployeeRequest;
import com.cavedesvins.employee.entity.Employee;
import com.cavedesvins.employee.repository.EmployeeRepository;
import com.cavedesvins.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    public PageResponse<EmployeeResponse> findAll(int page, int size) {
        return PageResponse.from(
                employeeRepository.findAll(new PageParams(page, size).toPageable()).map(this::toResponse)
        );
    }

    @Override
    public EmployeeResponse findById(Long id) {
        return toResponse(findEmployeeById(id));
    }

    @Override
    @Transactional
    public EmployeeResponse create(CreateEmployeeRequest request) {
        Employee employee = Employee.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .phone(request.phone())
                .email(request.email())
                .address(request.address())
                .hireDate(request.hireDate())
                .notes(request.notes())
                .build();
        return toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, UpdateEmployeeRequest request) {
        Employee employee = findEmployeeById(id);
        if (request.firstName() != null) employee.setFirstName(request.firstName());
        if (request.lastName() != null) employee.setLastName(request.lastName());
        if (request.phone() != null) employee.setPhone(request.phone());
        if (request.email() != null) employee.setEmail(request.email());
        if (request.address() != null) employee.setAddress(request.address());
        if (request.hireDate() != null) employee.setHireDate(request.hireDate());
        if (request.terminationDate() != null) employee.setTerminationDate(request.terminationDate());
        if (request.employmentStatus() != null) employee.setEmploymentStatus(request.employmentStatus());
        if (request.notes() != null) employee.setNotes(request.notes());
        return toResponse(employeeRepository.save(employee));
    }

    private Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    private EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(e.getId(), e.getFirstName(), e.getLastName(),
                e.getPhone(), e.getEmail(), e.getAddress(), e.getHireDate(),
                e.getTerminationDate(), e.getEmploymentStatus(), e.getNotes(),
                e.getCreatedAt(), e.getUpdatedAt());
    }
}
