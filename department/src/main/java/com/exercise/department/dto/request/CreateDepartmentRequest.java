package com.exercise.department.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateDepartmentRequest {

    @NotBlank(message = "Name ko được để trống")
    @Size(min = 2, max = 100, message = "Name phải từ 2-100 ký tự")
    private String name;
}
