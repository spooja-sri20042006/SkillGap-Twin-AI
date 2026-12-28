package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.OpportunityReadiness;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OpportunityReadinessRepository extends JpaRepository<OpportunityReadiness, Long> {

    List<OpportunityReadiness> findByUserIdOrderByAnalyzedAtDesc(Long userId);
}
