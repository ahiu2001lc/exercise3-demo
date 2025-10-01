package com.exercise.department.services.employee;

import com.exercise.department.dto.request.CreateEmployeeRequest;
import com.exercise.department.dto.response.DepartmentCheckProjection;
import com.exercise.department.dto.response.EmployeeDetailResponse;
import com.exercise.department.dto.response.EmployeeSummaryProjection;
import com.exercise.department.entities.DepartmentEntity;
import com.exercise.department.entities.EmployeeEntity;
import com.exercise.department.entities.EmployeeSkillEntity;
import com.exercise.department.entities.SkillEntity;
import com.exercise.department.repositories.DepartmentRepository;
import com.exercise.department.repositories.EmployeeRepository;
import com.exercise.department.repositories.SkillRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService{
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final SkillRepository skillRepository;
    private final EntityManager entityManager;

    @Transactional
    public EmployeeDetailResponse createEmployee(CreateEmployeeRequest request) {
        DepartmentCheckProjection p = departmentRepository.findDepartmentAndCheckEmail(
                request.getDepartmentId(), request.getEmail()
        );
        if (p == null) {
            throw new EntityNotFoundException("Department không tồn tại");
        }
        if (p.getEmployeeId() != null) {
            throw new IllegalArgumentException("Email đã tồn tại");
        }

        Set<Long> skillIds = new HashSet<>();
        for (CreateEmployeeRequest.EmployeeSkillRequest s : request.getSkills()) {
            if (!skillIds.add(s.getSkillId())) {
                throw new IllegalArgumentException("Skill_Id bị trùng: " + s.getSkillId());
            }
        }

        List<SkillEntity> skills = skillRepository.findAllById(skillIds);
        if (skills.size() != skillIds.size()) {
            throw new EntityNotFoundException("Có skill không tồn tại trong danh sách yêu cầu");
        }

        EmployeeEntity employee = new EmployeeEntity();
        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setAge(request.getAge());

        DepartmentEntity deptRef = entityManager.getReference(DepartmentEntity.class, p.getDepartmentId());
        employee.setDepartment(deptRef);

        Map<Long, SkillEntity> skillMap = skills.stream()
                .collect(Collectors.toMap(SkillEntity::getId, Function.identity()));

        for (CreateEmployeeRequest.EmployeeSkillRequest s : request.getSkills()) {
            SkillEntity skill = skillMap.get(s.getSkillId());

            EmployeeSkillEntity es = new EmployeeSkillEntity();
            es.setEmployee(employee);
            es.setSkill(skill);
            es.setLevel(s.getLevel());

            employee.getSkills().add(es);
        }

        EmployeeEntity saved = employeeRepository.save(employee);

        return new EmployeeDetailResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getAge(),
                new EmployeeDetailResponse.DepartmentSummary(p.getDepartmentId(), p.getDepartmentName()),
                saved.getSkills().stream()
                        .map(es -> new EmployeeDetailResponse.SkillSummary(
                                es.getSkill().getId(),
                                es.getSkill().getCode(),
                                es.getSkill().getName(),
                                es.getLevel()
                        ))
                        .toList()
        );
    }


    @Transactional(readOnly = true)
    public Page<EmployeeSummaryProjection> searchEmployees(
            String q, Long departmentId, String skillCode,
            Integer ageFrom, Integer ageTo, Pageable pageable) {
        Page<EmployeeSummaryProjection> page = employeeRepository.searchEmployees(
                q,
                departmentId,
                skillCode,
                ageFrom,
                ageTo,
                pageable);
        if(!page.hasContent()){
            throw new EntityNotFoundException("No employees found with given criteria");
        }
        return page;
    }

    @Transactional(readOnly = true)
    public EmployeeDetailResponse getEmployeeDetail(Long id) {
        EmployeeEntity e = employeeRepository.findWithDepartmentAndSkillsById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));

        List<EmployeeDetailResponse.SkillSummary> skills = e.getSkills().stream()
                .sorted(Comparator.comparing(es->es.getSkill().getId()))
                .map(es -> new EmployeeDetailResponse.SkillSummary(
                        es.getSkill().getId(),
                        es.getSkill().getCode(),
                        es.getSkill().getName(),
                        es.getLevel()
                ))
                .toList();

        EmployeeDetailResponse.DepartmentSummary department = new EmployeeDetailResponse.DepartmentSummary(
                e.getDepartment().getId(),
                e.getDepartment().getName()
        );

        return new EmployeeDetailResponse(
                e.getId(),
                e.getName(),
                e.getEmail(),
                e.getAge(),
                department,
                skills
        );
    }

    @Transactional(readOnly = true)
    public EmployeeDetailResponse getEmployeeN1(Long id) {
        EmployeeEntity e = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));

        List<EmployeeDetailResponse.SkillSummary> skills = e.getSkills().stream()
                .sorted(Comparator.comparing(es->es.getSkill().getId()))
                .map(es -> new EmployeeDetailResponse.SkillSummary(
                        es.getSkill().getId(),
                        es.getSkill().getCode(),
                        es.getSkill().getName(),
                        es.getLevel()
                ))
                .toList();

        EmployeeDetailResponse.DepartmentSummary department = new EmployeeDetailResponse.DepartmentSummary(
                e.getDepartment().getId(),
                e.getDepartment().getName()
        );

        return new EmployeeDetailResponse(
                e.getId(),
                e.getName(),
                e.getEmail(),
                e.getAge(),
                department,
                skills
        );
    }

    @Transactional
    public EmployeeDetailResponse updateEmployee(Long id, CreateEmployeeRequest request) {
        EmployeeEntity employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));

        if(employeeRepository.existsByEmailAndIdNot(request.getEmail(), id)){
                throw new IllegalArgumentException("Email đã đăng ký ở tài khoản khác");
        }

        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setAge(request.getAge());

        DepartmentEntity dept = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new EntityNotFoundException("Department not found: " + request.getDepartmentId()));
        employee.setDepartment(dept);

        employee.getSkills().clear();
        employeeRepository.flush();

        if (request.getSkills() != null) {
            List<Long> skillIds = request.getSkills().stream()
                    .map(CreateEmployeeRequest.EmployeeSkillRequest::getSkillId)
                    .toList();

            Set<Long> uniqueIds = new HashSet<>(skillIds);
            if (uniqueIds.size() != skillIds.size()) {
                throw new IllegalArgumentException("Skill_Id ko được trùng");
            }

            for (CreateEmployeeRequest.EmployeeSkillRequest su : request.getSkills()) {
                SkillEntity skill = skillRepository.findById(su.getSkillId())
                        .orElseThrow(() -> new EntityNotFoundException("Skill not found: " + su.getSkillId()));

                EmployeeSkillEntity es = new EmployeeSkillEntity();
                es.setEmployee(employee);
                es.setSkill(skill);
                es.setLevel(su.getLevel());
                entityManager.persist(es);
                employee.getSkills().add(es);
            }
        }

        EmployeeEntity saved = employeeRepository.save(employee);

        List<EmployeeDetailResponse.SkillSummary> skillDTOs = saved.getSkills().stream()
                .map(es -> new EmployeeDetailResponse.SkillSummary(
                        es.getSkill().getId(),
                        es.getSkill().getCode(),
                        es.getSkill().getName(),
                        es.getLevel()
                ))
                .toList();

        EmployeeDetailResponse.DepartmentSummary deptDTO = new EmployeeDetailResponse.DepartmentSummary(
                saved.getDepartment().getId(),
                saved.getDepartment().getName()
        );

        return new EmployeeDetailResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getAge(),
                deptDTO,
                skillDTOs
        );
    }

    @Transactional
    public void deleteEmployee(Long id) {
        EmployeeEntity employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));

        employeeRepository.delete(employee);
    }

}
