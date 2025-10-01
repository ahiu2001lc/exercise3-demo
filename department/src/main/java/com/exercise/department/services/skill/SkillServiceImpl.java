package com.exercise.department.services.skill;

import com.exercise.department.dto.request.CreateSkillRequest;
import com.exercise.department.dto.response.SkillResponse;
import com.exercise.department.entities.SkillEntity;
import com.exercise.department.repositories.SkillRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SkillServiceImpl implements SkillService{

    @Autowired
    private SkillRepository skillRepository;

    @Transactional
    public SkillResponse createSkill(CreateSkillRequest request){
        if(skillRepository.existsByCode(request.getCode())){
            throw new IllegalArgumentException("Skill code already exists: " + request.getCode());
        } else {
            SkillEntity skill = new SkillEntity();
            skill.setCode(request.getCode());
            skill.setName(request.getName());
            SkillEntity saved = skillRepository.save(skill);
            return new SkillResponse(saved.getId(), saved.getCode(), saved.getName());
        }
    }

    @Transactional(readOnly = true)
    public Page<SkillResponse> findAll(Pageable pageable) {
        Page<SkillEntity> page = skillRepository.findAll(pageable);
        return page.map(s -> new SkillResponse(
                s.getId(),
                s.getCode(),
                s.getName()
        ));
    }

    @Transactional(readOnly = true)
    public SkillResponse findById(Long id) {
        SkillEntity skill = skillRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Skill " + id + " not found"));
        return new SkillResponse(skill.getId(), skill.getCode(), skill.getName());
    }

    @Transactional
    public SkillResponse updateSkill(Long id, CreateSkillRequest request) {
        SkillEntity skill = skillRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Skill " + id + " not found"));
        skill.setCode(request.getCode());
        skill.setName(request.getName());
        SkillEntity saved = skillRepository.save(skill);
        return new SkillResponse(saved.getId(), saved.getCode(), saved.getName());
    }

    @Transactional
    public void deleteSkill(Long id) {
        if (!skillRepository.existsById(id)) {
            throw new EntityNotFoundException("Skill " + id + " not found");
        }
        skillRepository.deleteById(id);
    }
}
