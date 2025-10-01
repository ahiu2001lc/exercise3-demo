package com.exercise.department;

import com.exercise.department.dto.request.CreateEmployeeRequest;
import com.exercise.department.dto.response.EmployeeDetailResponse;
import com.exercise.department.dto.response.EmployeeSummaryProjection;
import com.exercise.department.entities.DepartmentEntity;
import com.exercise.department.entities.EmployeeEntity;
import com.exercise.department.entities.EmployeeSkillEntity;
import com.exercise.department.entities.SkillEntity;
import com.exercise.department.repositories.DepartmentRepository;
import com.exercise.department.repositories.EmployeeRepository;
import com.exercise.department.repositories.EmployeeSkillRepository;
import com.exercise.department.repositories.SkillRepository;
import com.exercise.department.services.employee.EmployeeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class EmployeeListTest {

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
    void findEmployeeWithN1() throws JsonProcessingException {

        EmployeeDetailResponse response = employeeService.getEmployeeN1(employee.getId());

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);
        System.out.println("Response: "+objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));

        assertTrue(queryCount > 1, "Expect more than 1 query (N+1 should happen)");
    }

    @Test
    void findEmployWithEntityGraph() throws JsonProcessingException {

        EmployeeDetailResponse response = employeeService.getEmployeeDetail(employee.getId());

        assertEquals("Alice", response.getName());
        assertEquals("ENGINEERING", response.getDepartment().getName());
        assertEquals(2, response.getSkills().size());
        assertEquals("Java", response.getSkills().get(0).getName());
        assertEquals("Python", response.getSkills().get(1).getName());

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count with EntityGraph: " + queryCount);
        System.out.println("Response: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
        assertTrue(queryCount < 2, "EntityGraph only use 1 query");
    }

    @Test
    void createEmployeeSuccess() throws JsonProcessingException {
        CreateEmployeeRequest request = new CreateEmployeeRequest(
                "Harry",
                "harry@gmail.com",
                25,
                department.getId(),
                List.of(
                        new CreateEmployeeRequest.EmployeeSkillRequest(skill.getId(), "ADVANCED")
                )
        );
        EmployeeDetailResponse response = employeeService.createEmployee(request);

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        assertNotNull(response.getId());
        assertEquals("Harry", response.getName());
        assertEquals("harry@gmail.com", response.getEmail());
        assertEquals(25, response.getAge());
        assertEquals(department.getId(), response.getDepartment().getId());
        System.out.println("Response: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
    }

    @Test
    void searchWithKeySuccess() throws JsonProcessingException {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name").ascending());
        Page<EmployeeSummaryProjection> result = employeeService.searchEmployees(
                "ali",
                department.getId(),
                "ja",
                18,
                35,
                pageable
        );
        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        assertEquals(1, result.getTotalElements());
        EmployeeSummaryProjection employee = result.getContent().get(0);
        assertEquals("Alice", employee.getName());
        assertEquals("alice@gmail.com", employee.getEmail());
        assertEquals("ENGINEERING", employee.getDepartmentName());

        System.out.println("Response: "+objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(employee));
    }

    @Test
    void updateEmployeeSuccess() throws JsonProcessingException {
        CreateEmployeeRequest request = new CreateEmployeeRequest(
                "Alice Update",
                "alice@example.com",
                30,
                department.getId(),
                List.of(
                        new CreateEmployeeRequest.EmployeeSkillRequest(skill.getId(), "INTERMEDIATE")
                )
        );
        EmployeeDetailResponse response = employeeService.updateEmployee(employee.getId(), request);

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        assertEquals("Alice Update", response.getName());
        assertEquals("alice@example.com", response.getEmail());
        assertEquals(department.getId(), response.getDepartment().getId());
        assertEquals(1, response.getSkills().size());
        assertEquals(skill.getCode(), response.getSkills().get(0).getCode());
        assertEquals("INTERMEDIATE", response.getSkills().get(0).getLevel());

        System.out.println("Response: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
    }

    @Test
    void deleteEmployeeSuccess(){
        employeeService.deleteEmployee(department.getId());

        Optional<EmployeeEntity> deleted = employeeRepository.findById(employee.getId());
        assertTrue(deleted.isEmpty(), "Employee should be deleted");

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        System.out.println("Employee with id = " + employee.getId() + " has been deleted");
    }
}
