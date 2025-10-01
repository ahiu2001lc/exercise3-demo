package com.exercise.department.controller;

import com.exercise.department.dto.request.CreateDepartmentRequest;
import com.exercise.department.dto.request.UpdateDepartmentRequest;
import com.exercise.department.dto.response.CreateDepartmentResponse;
import com.exercise.department.dto.response.DepartmentDetailResponse;
import com.exercise.department.dto.response.DepartmentTop5Response;
import com.exercise.department.dto.response.PageResponse;
import com.exercise.department.services.department.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateDepartmentResponse createDepartment(@Valid @RequestBody CreateDepartmentRequest request){
        return departmentService.createDepartment(request);
    }

    @GetMapping("/top")
    public List<DepartmentTop5Response> top5Department(){
        return departmentService.top5Department();
    }

    @GetMapping
    public PageResponse<CreateDepartmentResponse> searchDepartment(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction
    ){
        Sort sortObj = direction.equalsIgnoreCase("desc") ? Sort.by(sort)
                .descending() : Sort.by(sort).ascending();
        return departmentService.searchDepartment(q, PageRequest.of(page, size, sortObj));
    }

    @GetMapping("/{id}")
    public DepartmentDetailResponse getDepartmentById(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean includeEmployees
    ) {
        return departmentService.getDepartmentById(id, includeEmployees);
    }

    @PutMapping("/{id}")
    public DepartmentDetailResponse updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDepartmentRequest request
    ) {
        return departmentService.updateDepartment(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
    }
}
