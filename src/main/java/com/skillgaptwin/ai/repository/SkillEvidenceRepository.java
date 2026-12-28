package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.SkillEvidence;
import com.skillgaptwin.ai.enums.EvidenceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SkillEvidenceRepository extends JpaRepository<SkillEvidence, Long> {

    List<SkillEvidence> findByUserIdAndSkillId(Long userId, Long skillId);

    List<SkillEvidence> findByUserIdAndSkillIdOrderByCreatedAtDesc(Long userId, Long skillId);

    Optional<SkillEvidence> findByIdAndUserIdAndSkillId(Long id, Long userId, Long skillId);

    @Query("SELECT COUNT(DISTINCT se.skill.id) FROM SkillEvidence se WHERE se.user.id = :userId")
    long countDistinctSkillsWithEvidenceByUserId(@Param("userId") Long userId);

    Page<SkillEvidence> findByEvidenceStatus(EvidenceStatus status, Pageable pageable);
}
