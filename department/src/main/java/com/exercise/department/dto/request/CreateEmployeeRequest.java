package com.exercise.department.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CreateEmployeeRequest {

    @NotBlank(message = "Name ko đuược bỏ trống")
    @Pattern(regexp = "^[a-zA-Z ]+$", message = "Name chỉ được viết chữ cái")
    @Size(min = 2, max = 100, message = "Name phải từ 2-100 ký tự")
    private String name;

    @Email
    @NotBlank(message = "Email ko được bỏ trống")
    private  String email;

    @Min(value = 18, message = "Tuổi phải từ 18 đến 70")
    @Max(value = 70, message = "Tuổi phải từ 18 đến 70")
    private Integer age;

    @NotNull(message = "Department_Id ko được bỏ trống")
    private Long departmentId;

    @NotNull(message = "Skill ko được bỏ trống")
    private List<EmployeeSkillRequest> skills;

    @Data
    @AllArgsConstructor
    public static class EmployeeSkillRequest {
        @NotNull(message = "Skill_Id ko được bỏ trống")
        private Long skillId;

        private String level; // BEGINNER | INTERMEDIATE | ADVANCED
    }
}
