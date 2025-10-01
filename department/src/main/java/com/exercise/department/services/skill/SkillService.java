package com.exercise.department.services.skill;

import com.exercise.department.dto.request.CreateSkillRequest;
import com.exercise.department.dto.response.SkillResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SkillService {

    SkillResponse createSkill(CreateSkillRequest request);

    Page<SkillResponse> findAll(Pageable pageable);

    SkillResponse findById(Long id);

    SkillResponse updateSkill(Long id, CreateSkillRequest request);

    void deleteSkill(Long id);
}
