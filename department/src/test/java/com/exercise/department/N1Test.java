package com.exercise.department;

import com.exercise.department.entities.DepartmentEntity;
import com.exercise.department.entities.EmployeeEntity;
import com.exercise.department.entities.EmployeeSkillEntity;
import com.exercise.department.entities.SkillEntity;
import com.exercise.department.repositories.DepartmentRepository;
import com.exercise.department.repositories.EmployeeRepository;
import com.exercise.department.repositories.EmployeeSkillRepository;
import com.exercise.department.repositories.SkillRepository;
import com.exercise.department.services.employee.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class N1Test {
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeSkillRepository employeeSkillRepository;

    @Autowired
    private SkillRepository skillRepository;

    private DepartmentEntity department;
    private SkillEntity skill;
    private EmployeeEntity employee;
    private EmployeeSkillEntity employeeSkill;
    private Statistics statistics;
    private long queryCount;

    @BeforeEach
    void setUp() {
        entityManager.createNativeQuery("ALTER TABLE employee ALTER COLUMN id RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("ALTER TABLE department ALTER COLUMN id RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("ALTER TABLE skill ALTER COLUMN id RESTART WITH 1").executeUpdate();

        department = departmentRepository.save(new DepartmentEntity(null, "ENGINEERING", null, null));
        skill = skillRepository.save(new SkillEntity(null, "JAVA", "Java", null));

        employee = employeeRepository.save(new EmployeeEntity(null, "Alice", "alice@gmail.com", 25, department, null, null));
        employeeSkill = employeeSkillRepository.save(new EmployeeSkillEntity(employee, skill, "ADVANCED"));

        skill = skillRepository.save(new SkillEntity(null, "PYTHON", "Python", null));
        employeeSkill = employeeSkillRepository.save(new EmployeeSkillEntity(employee, skill, "ADVANCED"));

        entityManager.flush();
        entityManager.clear();

        Session session = entityManager.unwrap(Session.class);
        statistics = session.getSessionFactory().getStatistics();
        statistics.clear();
    }

    @Test
    void lazyInitializationOutsideTransaction() {
        EmployeeEntity e = employeeRepository.findById(1L).orElseThrow();

        assertThrows(org.hibernate.LazyInitializationException.class, () -> {

            String deptName = e.getDepartment().getName();
            System.out.println(deptName);
        });
    }
}
