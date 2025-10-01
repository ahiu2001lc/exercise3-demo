package com.exercise.department;

import com.exercise.department.dto.request.CreateDepartmentRequest;
import com.exercise.department.dto.request.CreateEmployeeRequest;
import com.exercise.department.dto.request.UpdateDepartmentRequest;
import com.exercise.department.dto.response.*;
import com.exercise.department.entities.DepartmentEntity;
import com.exercise.department.entities.EmployeeEntity;
import com.exercise.department.entities.EmployeeSkillEntity;
import com.exercise.department.entities.SkillEntity;
import com.exercise.department.repositories.DepartmentRepository;
import com.exercise.department.repositories.EmployeeRepository;
import com.exercise.department.repositories.EmployeeSkillRepository;
import com.exercise.department.repositories.SkillRepository;
import com.exercise.department.services.department.DepartmentService;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class DepartmentListTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private EmployeeSkillRepository employeeSkillRepository;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    private DepartmentEntity department;
    private EmployeeEntity employee;
    private EmployeeSkillEntity employeeSkill;
    private SkillEntity skill;
    private Session session;
    private Statistics statistics;
    private Long queryCount;

    @BeforeEach
    void setUp(){
        entityManager.createNativeQuery("ALTER TABLE employee ALTER COLUMN id RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("ALTER TABLE department ALTER COLUMN id RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("ALTER TABLE skill ALTER COLUMN id RESTART WITH 1").executeUpdate();

        department = departmentRepository.save(new DepartmentEntity(null, "Engineering", null, null));
        skill = skillRepository.save(new SkillEntity(null, "JAVA", "Java", null));
        employee = employeeRepository.save(new EmployeeEntity(null, "Alice", "alice@gmail.com", 25, department, null, null));
        employeeSkill = employeeSkillRepository.save(new EmployeeSkillEntity(employee, skill, "ADVANCED"));

        skill = skillRepository.save(new SkillEntity(null, "PYTHON", "Python", null));

        entityManager.clear();
        entityManager.flush();

        session = entityManager.unwrap(Session.class);
        statistics = session.getSessionFactory().getStatistics();
        statistics.clear();
    }

    @Test
    void CreateDepartmentTest_Success() throws JsonProcessingException {
        CreateDepartmentRequest request = new CreateDepartmentRequest(
                "Finance"
        );
        CreateDepartmentResponse response = departmentService.createDepartment(request);

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: "+ queryCount);

        assertNotNull(response.getId());
        assertEquals("Finance", response.getName());
        System.out.println("Response: "+ objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
    }

    @Test
    void CreateDepartmentTest_Fail() throws JsonProcessingException {
        CreateDepartmentRequest request = new CreateDepartmentRequest(
                "Engineering"
        );
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.createDepartment(request) // code sẽ throw exception
        );

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: "+ queryCount);

        String actualMessage = exception.getMessage();
        String expectedMessage = "Name đã tồn tại!";

        assertEquals(expectedMessage, actualMessage);
    }

    @Test
    void Top5Department_Test() throws JsonProcessingException {
        CreateDepartmentRequest request = new CreateDepartmentRequest(
                "Finance"
        );
        CreateDepartmentResponse response = departmentService.createDepartment(request);
        System.out.println("Create department Finance: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));

        CreateEmployeeRequest request1 = new CreateEmployeeRequest(
                "Harry",
                "harry@gmail.com",
                24,
                response.getId(),
                List.of(
                        new CreateEmployeeRequest.EmployeeSkillRequest(1L, "INTERMEDIATE")
                )
        );
        EmployeeDetailResponse response1 = employeeService.createEmployee(request1);
        System.out.println("Create employee Harry: "+objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response1));

        CreateEmployeeRequest request2 = new CreateEmployeeRequest(
                "John",
                "john@gmail.com",
                23,
                response.getId(),
                List.of(
                        new CreateEmployeeRequest.EmployeeSkillRequest(2L, "BEGINNER")
                )
        );
        EmployeeDetailResponse response2 = employeeService.createEmployee(request2);
        System.out.println("Create employee John: "+objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response2));

        List<DepartmentTop5Response> result = departmentService.top5Department();
        System.out.println("Response: "+ objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));
        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);
    }

    @Test
    void SearchDepartmentWithPageable_Test() throws JsonProcessingException{
        Pageable pageable = PageRequest.of(0, 10);
        PageResponse<CreateDepartmentResponse> response = departmentService.searchDepartment("en", pageable);

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        assertEquals(1, response.getContent().size());
        assertEquals(1, response.getContent().get(0).getId());
        assertEquals("Engineering", response.getContent().get(0).getName());
        System.out.println("Response: "+objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
    }

    @Test
    void SearchDepartmentWithEmployees_Test() throws JsonProcessingException{
        DepartmentDetailResponse response = departmentService.getDepartmentById(department.getId(), true);

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        assertEquals("Engineering", response.getName());
        assertEquals(1, response.getEmployees().size());
        System.out.println("Response: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
    }

    @Test
    void UpdateDepartment_Test() throws JsonProcessingException{
        UpdateDepartmentRequest request = new UpdateDepartmentRequest(
                "Finance"
        );
        DepartmentDetailResponse response = departmentService.updateDepartment(department.getId(), request);

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        assertEquals("Finance", response.getName());
        System.out.println("Response: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
    }

    @Test
    void DeleteDepartment_Test() throws JsonProcessingException{
        departmentService.deleteDepartment(department.getId());

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        Pageable pageable = PageRequest.of(0, 10);
        Page<DepartmentEntity> result = departmentRepository.findAll(pageable);

        assertTrue(result.isEmpty());
    }
}
