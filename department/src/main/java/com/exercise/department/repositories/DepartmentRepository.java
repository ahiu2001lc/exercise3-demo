package com.exercise.department.repositories;

import com.exercise.department.dto.response.DepartmentCheckProjection;
import com.exercise.department.entities.DepartmentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<DepartmentEntity, Long> {

    boolean existsByName(String name);

    Page<DepartmentEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);


    @Query(value = """
        select d.id, d.name, count(e.id) as employee_count
        from department d
        left join employee e on e.department_id = d.id
        group by d.id, d.name
        order by employee_count desc
        limit 5
    """, nativeQuery = true)
    List<Object[]> top5Department();


    @Query("""
        select d.id as departmentId, d.name as departmentName, e.id as employeeId
        from DepartmentEntity d
        left join d.employees e with e.email = :email
        where d.id = :departmentId
    """)
    DepartmentCheckProjection findDepartmentAndCheckEmail(
            @Param("departmentId") Long departmentId,
            @Param("email") String email
    );

    @Query("SELECT DISTINCT d FROM DepartmentEntity d LEFT JOIN FETCH d.employees WHERE d.id = :id")
    Optional<DepartmentEntity> findByIdWithEmployees(@Param("id") Long id);

    boolean existsByNameAndIdNot(String name, Long id);
}
