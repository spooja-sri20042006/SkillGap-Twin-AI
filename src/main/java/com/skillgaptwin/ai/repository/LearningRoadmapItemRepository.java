package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.LearningRoadmapItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningRoadmapItemRepository extends JpaRepository<LearningRoadmapItem, Long> {

    List<LearningRoadmapItem> findByRoadmapIdOrderBySequenceNumberAsc(Long roadmapId);
}
