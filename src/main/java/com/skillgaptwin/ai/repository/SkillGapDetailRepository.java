package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.SkillGapDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillGapDetailRepository extends JpaRepository<SkillGapDetail, Long> {

    List<SkillGapDetail> findByAnalysisId(Long analysisId);
}
