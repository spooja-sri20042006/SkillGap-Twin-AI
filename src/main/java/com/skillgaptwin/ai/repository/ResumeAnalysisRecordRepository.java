package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.ResumeAnalysisRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeAnalysisRecordRepository extends JpaRepository<ResumeAnalysisRecord, Long> {

    List<ResumeAnalysisRecord> findByUserIdOrderByAnalyzedAtDesc(Long userId);
}
