package com.exercise.department.services.department;


import com.exercise.department.dto.request.CreateDepartmentRequest;
import com.exercise.department.dto.request.UpdateDepartmentRequest;
import com.exercise.department.dto.response.CreateDepartmentResponse;
import com.exercise.department.dto.response.DepartmentDetailResponse;
import com.exercise.department.dto.response.DepartmentTop5Response;
import com.exercise.department.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DepartmentService {

    CreateDepartmentResponse createDepartment(CreateDepartmentRequest request);

    PageResponse<CreateDepartmentResponse> searchDepartment(String q, Pageable pageable);

    DepartmentDetailResponse getDepartmentById(Long id, boolean includeEmployees);

    DepartmentDetailResponse updateDepartment(Long id, UpdateDepartmentRequest request);

    void deleteDepartment(Long id);

    List<DepartmentTop5Response> top5Department();
}
