package com.exercise.department.dto.response;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class EmployeeOfDepartmentResponse {
    private Long id;
    private String name;
    private String email;

    public EmployeeOfDepartmentResponse(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }
}
