package com.exercise.department.repositories;

import com.exercise.department.dto.response.EmployeeSummaryProjection;
import com.exercise.department.entities.EmployeeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long>, JpaSpecificationExecutor<EmployeeEntity> {

    boolean existsByEmail(String email);

    @Query("""
        SELECT  e.id AS id,
                e.name AS name,
                e.email AS email,
                d.name AS departmentName,
                COUNT(es.skill.id) AS skillCount
        FROM EmployeeEntity e
        JOIN e.department d
        LEFT JOIN e.skills es
        WHERE (:q IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(e.email) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:departmentId IS NULL OR d.id = :departmentId)
          AND (:skillCode IS NULL OR LOWER(es.skill.code) LIKE LOWER(CONCAT('%', :skillCode, '%')))
          AND (:ageFrom IS NULL OR e.age >= :ageFrom)
          AND (:ageTo IS NULL OR e.age <= :ageTo)
        GROUP BY e.id, e.name, e.email, d.name
        """)
    Page<EmployeeSummaryProjection> searchEmployees(
            @Param("q") String q,
            @Param("departmentId") Long departmentId,
            @Param("skillCode") String skillCode,
            @Param("ageFrom") Integer ageFrom,
            @Param("ageTo") Integer ageTo,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"department", "skills", "skills.skill"})
    Optional<EmployeeEntity> findWithDepartmentAndSkillsById(Long id);

    boolean existsByEmailAndIdNot(String email, Long id);
}
