package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.SkillDependency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillDependencyRepository extends JpaRepository<SkillDependency, Long> {

    List<SkillDependency> findBySkillId(Long skillId);

    List<SkillDependency> findByPrerequisiteSkillId(Long prerequisiteSkillId);

    boolean existsBySkillIdAndPrerequisiteSkillId(Long skillId, Long prerequisiteSkillId);
}
