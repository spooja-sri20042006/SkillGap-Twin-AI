package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.JobOpportunity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobOpportunityRepository extends JpaRepository<JobOpportunity, Long> {

    Page<JobOpportunity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
