package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.JobOpportunitySkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobOpportunitySkillRepository extends JpaRepository<JobOpportunitySkill, Long> {

    List<JobOpportunitySkill> findByJobOpportunityId(Long jobOpportunityId);
}
