package com.exercise.department.services.employee;

import com.exercise.department.dto.request.CreateEmployeeRequest;
import com.exercise.department.dto.response.EmployeeDetailResponse;
import com.exercise.department.dto.response.EmployeeSummaryProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {
    EmployeeDetailResponse createEmployee(CreateEmployeeRequest request);

    Page<EmployeeSummaryProjection> searchEmployees(
            String q, Long departmentId, String skillCode,
            Integer ageFrom, Integer ageTo, Pageable pageable);

    EmployeeDetailResponse getEmployeeDetail(Long id);

    EmployeeDetailResponse updateEmployee(Long id, CreateEmployeeRequest request);

    void deleteEmployee(Long id);

    EmployeeDetailResponse getEmployeeN1(Long id);
}
