package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.LearningRoadmap;
import com.skillgaptwin.ai.enums.RoadmapStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LearningRoadmapRepository extends JpaRepository<LearningRoadmap, Long> {

    List<LearningRoadmap> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<LearningRoadmap> findFirstByUserIdAndRoadmapStatusOrderByCreatedAtDesc(Long userId, RoadmapStatus status);
}
