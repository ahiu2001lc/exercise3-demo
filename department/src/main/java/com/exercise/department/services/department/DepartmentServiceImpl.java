package com.exercise.department.services.department;

import com.exercise.department.dto.request.CreateDepartmentRequest;
import com.exercise.department.dto.request.UpdateDepartmentRequest;
import com.exercise.department.dto.response.*;
import com.exercise.department.entities.DepartmentEntity;
import com.exercise.department.repositories.DepartmentRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService{

    private final DepartmentRepository departmentRepository;

    @Transactional
    public CreateDepartmentResponse createDepartment(CreateDepartmentRequest request){
        if(departmentRepository.existsByName(request.getName())){
            throw new IllegalArgumentException("Name đã tồn tại!");
        }
        DepartmentEntity department = new DepartmentEntity();
        department.setName(request.getName());
        DepartmentEntity saved = departmentRepository.save(department);
        return new CreateDepartmentResponse(saved.getId(), saved.getName(), saved.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public List<DepartmentTop5Response> top5Department(){
        List<Object[]> rows = departmentRepository.top5Department();
        return rows.stream()
                .map(r -> new DepartmentTop5Response(
                        ((Number) r[0]).longValue(),
                        (String) r[1],
                        ((Number) r[2]).longValue()
                )).toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<CreateDepartmentResponse> searchDepartment(String q, Pageable pageable){
        Page<DepartmentEntity> page;
        if(q == null || q.isBlank()){
            page = departmentRepository.findAll(pageable);
        } else {
            page = departmentRepository.findByNameContainingIgnoreCase(q, pageable);
        }
        Page<CreateDepartmentResponse> mapped = page.map(d ->
                new CreateDepartmentResponse(d.getId(), d.getName(), d.getCreatedAt()));

        return new PageResponse<>(mapped);
    }

    @Transactional(readOnly = true)
    public DepartmentDetailResponse getDepartmentById(Long id, boolean includeEmployees){
        DepartmentEntity department;
        List<EmployeeOfDepartmentResponse> employees = null;
        if(includeEmployees){
            department = departmentRepository.findByIdWithEmployees(id)
                    .orElseThrow(()->new EntityNotFoundException("Department " + id + " not found"));

            employees = department.getEmployees().stream()
                    .map(employee -> new EmployeeOfDepartmentResponse(
                            employee.getId(),
                            employee.getName(),
                            employee.getEmail())).toList();
        }else {
            department = departmentRepository.findById(id)
                    .orElseThrow(()-> new EntityNotFoundException("Department " + id + " not found"));
        }
        return new DepartmentDetailResponse(
                department.getId(),
                department.getName(),
                department.getCreatedAt(),
                employees
        );
    }

    @Transactional
    public DepartmentDetailResponse updateDepartment(Long id, UpdateDepartmentRequest request){
        DepartmentEntity department = departmentRepository.findById(id)
                .orElseThrow(()->new EntityNotFoundException("Department " + id + " not found"));

        if(departmentRepository.existsByNameAndIdNot(request.getName(), id)){
            throw new IllegalArgumentException("Name đã tồn tại ở Department khác");
        }
        department.setName(request.getName());
        DepartmentEntity saved = departmentRepository.save(department);

        return new DepartmentDetailResponse(
                saved.getId(),
                saved.getName(),
                saved.getCreatedAt(),
                null
        );
    }

    @Transactional
    public void deleteDepartment(Long id) {
        DepartmentEntity department = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department " + id + " not found"));
        departmentRepository.delete(department);
    }
}
