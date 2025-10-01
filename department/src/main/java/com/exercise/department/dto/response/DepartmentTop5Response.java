package com.exercise.department.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentTop5Response {
    private Long id;
    private String name;
    private Long employeeCount;
}
