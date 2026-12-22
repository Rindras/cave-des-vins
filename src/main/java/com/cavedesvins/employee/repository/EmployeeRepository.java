package com.cavedesvins.employee.repository;

import com.cavedesvins.employee.entity.Employee;
import com.cavedesvins.employee.enums.EmploymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Page<Employee> findByEmploymentStatus(EmploymentStatus status, Pageable pageable);
}
