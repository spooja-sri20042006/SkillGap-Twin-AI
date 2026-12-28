package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.TeamSkillAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamSkillAnalysisRepository extends JpaRepository<TeamSkillAnalysis, Long> {

    List<TeamSkillAnalysis> findByTeamId(Long teamId);
}
