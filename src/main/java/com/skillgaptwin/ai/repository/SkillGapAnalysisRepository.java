package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.SkillGapAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillGapAnalysisRepository extends JpaRepository<SkillGapAnalysis, Long> {

    List<SkillGapAnalysis> findByUserIdOrderByAnalysisDateDesc(Long userId);

    Optional<SkillGapAnalysis> findFirstByUserIdAndCareerRoleIdOrderByAnalysisDateDesc(Long userId, Long careerRoleId);
}
