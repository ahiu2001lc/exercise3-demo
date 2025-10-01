package com.exercise.department.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SkillResponse {
    private Long id;
    private String code;
    private String name;
}
