package com.exercise.department.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
public class EmployeeDetailResponse {
    private Long id;
    private String name;
    private String email;
    private Integer age;
    private DepartmentSummary department;
    private List<SkillSummary> skills;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DepartmentSummary {
        private Long id;
        private String name;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SkillSummary {
        private Long id;
        private String code;
        private String name;
        private String level;
    }
}
