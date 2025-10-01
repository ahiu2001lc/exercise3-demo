package com.exercise.department;

import com.exercise.department.dto.request.CreateSkillRequest;
import com.exercise.department.dto.response.SkillResponse;
import com.exercise.department.entities.DepartmentEntity;
import com.exercise.department.entities.EmployeeEntity;
import com.exercise.department.entities.EmployeeSkillEntity;
import com.exercise.department.entities.SkillEntity;
import com.exercise.department.repositories.DepartmentRepository;
import com.exercise.department.repositories.EmployeeRepository;
import com.exercise.department.repositories.EmployeeSkillRepository;
import com.exercise.department.repositories.SkillRepository;
import com.exercise.department.services.skill.SkillService;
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

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class SkillListTest {
    @Autowired
    private SkillService skillService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeSkillRepository employeeSkillRepository;

    @Autowired
    private SkillRepository skillRepository;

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

        entityManager.clear();
        entityManager.flush();

        session = entityManager.unwrap(Session.class);
        statistics = session.getSessionFactory().getStatistics();
        statistics.clear();
    }

    @Test
    void CreateSkillAndFindALl_Test() throws JsonProcessingException{
        Pageable pageable = PageRequest.of(0, 10);
        CreateSkillRequest request = new CreateSkillRequest(
                "PYTHON",
                "Python"
        );
        SkillResponse response = skillService.createSkill(request);
        assertEquals("PYTHON", response.getCode());
        System.out.println("Response: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));

        Page<SkillResponse> result = skillService.findAll(pageable);

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        assertEquals(2, result.getContent().size());
        System.out.println("Result: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));
    }

    @Test
    void FindById_Test() throws JsonProcessingException{
        SkillResponse response = skillService.findById(skill.getId());

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        assertEquals("JAVA", response.getCode());
        System.out.println("Response: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
    }

    @Test
    void UpdateSkill_Test() throws JsonProcessingException{
        CreateSkillRequest request = new CreateSkillRequest(
                "REACT",
                "React"
        );

        SkillResponse response = skillService.updateSkill(skill.getId(), request);

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        assertEquals("REACT", response.getCode());
        SkillResponse result = skillService.findById(skill.getId());

        System.out.println("Result: " + objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));
    }

    @Test
    void DeleteSkill_Test() throws JsonProcessingException{
        Pageable pageable = PageRequest.of(0, 10);
        skillService.deleteSkill(skill.getId());

        queryCount = statistics.getPrepareStatementCount();
        System.out.println("Query count: " + queryCount);

        Page<SkillResponse> response = skillService.findAll(pageable);
        assertTrue(response.isEmpty());
    }
}
