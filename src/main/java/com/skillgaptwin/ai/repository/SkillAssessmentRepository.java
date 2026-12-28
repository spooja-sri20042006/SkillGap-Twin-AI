package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.SkillAssessment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillAssessmentRepository extends JpaRepository<SkillAssessment, Long> {

    Page<SkillAssessment> findByUserIdOrderByStartedAtDesc(Long userId, Pageable pageable);

    List<SkillAssessment> findByUserIdAndSkillIdOrderByStartedAtDesc(Long userId, Long skillId);
}
