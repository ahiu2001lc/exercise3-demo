package com.exercise.department.repositories;

import com.exercise.department.entities.SkillEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<SkillEntity, Long> {

    boolean existsByCode(String code);

    @Query("select s from SkillEntity s where s.id in :ids")
    List<SkillEntity> findAllByIdIn(@Param("ids") List<Long> ids);
}
