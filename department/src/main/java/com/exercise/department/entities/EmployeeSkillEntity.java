package com.exercise.department.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "employee_skill")
public class EmployeeSkillEntity {

    @EmbeddedId
    private EmployeeSkillId id = new EmployeeSkillId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("employeeId")
    private EmployeeEntity employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("skillId")
    private SkillEntity skill;

    @Column(length = 20)
    private String level;

    public EmployeeSkillEntity(EmployeeEntity employee, SkillEntity skill, String level){
        this.employee = employee;
        this.skill = skill;
        this.level = level;
    }
}
