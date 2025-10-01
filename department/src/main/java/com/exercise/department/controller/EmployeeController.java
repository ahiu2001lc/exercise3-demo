package com.exercise.department.controller;

import com.exercise.department.dto.request.CreateEmployeeRequest;
import com.exercise.department.dto.response.EmployeeDetailResponse;
import com.exercise.department.dto.response.EmployeeSummaryProjection;
import com.exercise.department.dto.response.PageResponse;
import com.exercise.department.services.employee.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDetailResponse createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        return employeeService.createEmployee(request);
    }

    @GetMapping("/search")
    public PageResponse<EmployeeSummaryProjection> searchEmployees(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String skillCode,
            @RequestParam(required = false) Integer ageFrom,
            @RequestParam(required = false) Integer ageTo,
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        Page<EmployeeSummaryProjection> page = employeeService.searchEmployees(q, departmentId, skillCode, ageFrom, ageTo, pageable);
        return new PageResponse<>(page);
    }

    @GetMapping("/{id}")
    public EmployeeDetailResponse getEmployeeById(@PathVariable Long id) {
        return employeeService.getEmployeeDetail(id);
    }

    @GetMapping("/n1/{id}")
    public EmployeeDetailResponse getEmployeeN1(@PathVariable Long id) {
        return employeeService.getEmployeeN1(id);
    }

    @PutMapping("/{id}")
    public EmployeeDetailResponse updateEmployee(
            @PathVariable Long id,
            @RequestBody CreateEmployeeRequest request
    ) {
        return employeeService.updateEmployee(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
    }

}
