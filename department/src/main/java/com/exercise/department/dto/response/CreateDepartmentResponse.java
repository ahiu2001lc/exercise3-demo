package com.exercise.department.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class CreateDepartmentResponse {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
}
