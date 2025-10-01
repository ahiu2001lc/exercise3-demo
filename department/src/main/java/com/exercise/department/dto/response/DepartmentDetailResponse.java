package com.exercise.department.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class DepartmentDetailResponse {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
    List<EmployeeOfDepartmentResponse> employees;
}
