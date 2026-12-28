package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.SkillProgressHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillProgressHistoryRepository extends JpaRepository<SkillProgressHistory, Long> {

    List<SkillProgressHistory> findByUserIdAndSkillIdOrderByRecordedAtAsc(Long userId, Long skillId);

    Page<SkillProgressHistory> findByUserIdAndSkillIdOrderByRecordedAtDesc(
            Long userId, Long skillId, Pageable pageable);
}
