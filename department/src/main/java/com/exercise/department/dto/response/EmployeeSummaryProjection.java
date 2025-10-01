package com.exercise.department.dto.response;

public interface EmployeeSummaryProjection {
    Long getId();
    String getName();
    String getEmail();
    String getDepartmentName();
    Integer getSkillCount();
}
