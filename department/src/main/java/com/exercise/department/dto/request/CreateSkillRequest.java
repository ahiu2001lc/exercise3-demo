package com.exercise.department.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateSkillRequest {

    @NotBlank(message = "Code ko được bỏ trống")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Code chỉ được viết in hoa, số hoặc gạch dưới")
    @Size(min = 2, max = 50, message = "Code phải từ 2-50 ký tự")
    private String code;

    @NotBlank(message = "Name ko được bỏ trống")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Name chỉ được viết chữ, số hoặc gạch dưới")
    @Size(min = 2, max = 100, message = "Name phải từ 2-100 ký tự")
    private String name;
}
